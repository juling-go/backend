package org.julinggo.julinggo.global.auth.service;

import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.julinggo.julinggo.domain.user.entity.RoleType;
import org.julinggo.julinggo.domain.user.entity.User;
import org.julinggo.julinggo.domain.user.entity.UserDetailsImpl;
import org.julinggo.julinggo.domain.user.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // 1. DB에서 직접 조회할 때 (ex. 최초 로그인)
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new UsernameNotFoundException(
                "User not found with email: " + email));
        return new UserDetailsImpl(user);
    }

    public UserDetails loadUserByClaims(Claims claims) {
        // 2. JWT Claims에서 추출한 정보로 구성할 때 (DB 조회 안 함)
        Long id = Long.parseLong(claims.getSubject()); // subject에서 id 추출
        String email = claims.get("email", String.class); // email 클레임에서 추출
        String roleStr = claims.get("role", String.class);
        
        RoleType role = RoleType.valueOf(roleStr);

        return new UserDetailsImpl(id, email, role);
    }
}
