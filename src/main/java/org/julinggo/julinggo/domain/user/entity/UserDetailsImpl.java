package org.julinggo.julinggo.domain.user.entity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class UserDetailsImpl implements UserDetails {
    
    @Getter
    private final Long id;
    @Getter
    private final String email;
    @Getter
    private final RoleType role;
    
    // 1. User 엔티티를 받아 생성하는 생성자 (DB 조회 시 사용)
    public UserDetailsImpl(User user) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.role = user.getRole();
    }
    
    // 2. ID, Email, Role만 받아 생성하는 생성자 (Claims 기반 생성 시 사용)
    public UserDetailsImpl(Long id, String email, RoleType role) {
        this.id = id;
        this.email = email;
        this.role = role;
    }
    
    @Override
    public String getUsername() {
        return this.email;
    }
    
    @Override
    public String getPassword() {
        return ""; // JWT 사용 시 비밀번호는 비워두어도 무방합니다.
    }
    
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new ArrayList<>();
        // RoleType enum의 이름을 기반으로 권한 생성
        authorities.add(new SimpleGrantedAuthority("ROLE_" + this.role.name()));
        return authorities;
    }
    
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }
    
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }
    
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
    
    @Override
    public boolean isEnabled() {
        return true;
    }
}
