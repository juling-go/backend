package org.julinggo.julinggo.global.auth.service;


import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.julinggo.julinggo.domain.user.entity.User;
import org.julinggo.julinggo.domain.user.entity.UserDetailsImpl;
import org.julinggo.julinggo.domain.user.repository.UserRepository;
import org.julinggo.julinggo.global.auth.entity.OAuth2UserInfo;
import org.julinggo.julinggo.global.exception.BusinessException;
import org.julinggo.julinggo.global.exception.ErrorCode;
import org.julinggo.julinggo.global.jwt.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final Logger log = LoggerFactory.getLogger(AuthService.class);
    
    private final UserRepository userRepository;
    
    private final GoogleTokenVerifier googleTokenVerifier; // Provider 별 토큰 검증기 (아래에서 생성)
    private final KakaoTokenVerifier kakaoTokenVerifier;
    private final NaverTokenVerifier naverTokenVerifier;
    private final JwtUtil jwtUtil;
    
    @Transactional
    public String socialLogin(String provider, String providerAccessToken) {
        // 1. Provider에 맞는 검증기를 통해 사용자 정보(OAuth2UserInfo) 가져오기
        OAuth2UserInfo attributes;
        if ("google".equalsIgnoreCase(provider)) {
            attributes = googleTokenVerifier.verify(providerAccessToken);
        } else if ("kakao".equalsIgnoreCase(provider)) {
            attributes = kakaoTokenVerifier.verify(providerAccessToken);
        } else if ("naver".equalsIgnoreCase(provider)) {
            attributes = naverTokenVerifier.verify(providerAccessToken);
        } else {
            throw new BusinessException(ErrorCode.UNSUPPORTED_OAUTH_PROVIDER,
                "Unsupported OAuth provider: " + provider);
        }
        // log.info("OAuth provider: {}, {}", attributes.getProviderId(), attributes.getProvider());
        // 2. 사용자 정보로 DB에서 조회 또는 신규 가입
        UserDetailsImpl userDetailsImpl = saveOrUpdate(attributes);
        
        // 3. ★★★ 해결책 ★★★
        // DB에서 조회한 Member(UserDetails) 객체를 기반으로 Authentication 객체 생성
        Authentication authentication = createAuthentication(userDetailsImpl);
        
        // 3. 우리 서비스의 JWT 생성 및 반환
        return jwtUtil.generateAccessToken(authentication);
    }
    
    /**
     * UserDetails 객체를 기반으로 Authentication 객체를 생성하여 반환
     *
     * @param userDetails DB에서 조회한 사용자 정보 (Member 엔티티)
     * @return 인증 정보가 담긴 Authentication 객체
     */
    private Authentication createAuthentication(UserDetails userDetails) {
        // UsernamePasswordAuthenticationToken(principal, credentials, authorities)
        return new UsernamePasswordAuthenticationToken(
            userDetails, // principal: 사용자 정보
            null,          // credentials: 비밀번호는 null 처리
            userDetails.getAuthorities() // authorities: 사용자의 권한 목록
        );
    }
    
    // CustomOAuth2UserService와 중복되던 로직을 공통 메서드로 분리
    @Transactional
    public UserDetailsImpl saveOrUpdate(OAuth2UserInfo attributes) {
        Optional<User> userOptional = userRepository.findByProviderAndProviderId(attributes.getProvider(), attributes.getProviderId());
        
        if (userOptional.isPresent()) {
            // 기존 회원인 경우
            return new UserDetailsImpl(userOptional.get());
        } else {
            // 신규 회원인 경우
//            Member newMember = attributes.toMemberEntity();
//            memberRepository.save(newMember);
            
            User user = attributes.toUserEntity(
                attributes.getNickname() + "_" + attributes.getProviderId());
            // log.info("oauthmember: {}", newOAuthMember.getProviderId());
            return new UserDetailsImpl(userRepository.save(user));
        }
    }

//    @Transactional
//    public void registerUserDetailsImpl(
//        UserDetailsImpl UserDetailsImpl,
//        OAuthRegisterRequestDto oAuthRegisterRequestDto
//    ) {
//        Optional<Member> existingMember = memberRepository.findByNickname(oAuthRegisterRequestDto.getNickname());
//        if (existingMember.isPresent()) {
//            throw new BusinessException(ErrorCode.NICKNAME_DUPLICATION, oAuthRegisterRequestDto.getNickname());
//        }
//        Member finalMember = memberRepository.findById(member.getId())
//            .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
//        finalMember.updateMember(oAuthRegisterRequestDto.getNickname());
//        finalMember.updateIsRegistered(true);
//        List<Term> requiredTerms = termRepository.findAllByIsRequired(true);
//        List<UserConsent> userConsents = requiredTerms.stream()
//            .map(term -> new UserConsent(finalMember, term, true))
//            .toList();
//        finalMember.getUserConsents().addAll(userConsents);
//        memberRepository.save(finalMember);
//    }
}
