package org.julinggo.julinggo.global.auth.entity;

import java.util.Map;
import lombok.Builder;
import lombok.Getter;
import org.julinggo.julinggo.domain.user.entity.ProviderType;

@Getter
public class OAuth2UserInfo {
    
    private final String accessToken;
    private final Map<String, Object> attributes;
    private final String nameAttributeKey;
    private final String name;
    private final String nickname;
    private final String email;
    private final String phoneNumber;
    private final String providerId;
    private final ProviderType provider;
    
    @Builder
    public OAuth2UserInfo(
        String accessToken,
        Map<String, Object> attributes,
        String nameAttributeKey,
        String name,
        String nickname,
        String email,
        String phoneNumber,
        String providerId,
        ProviderType provider
    ) {
        this.accessToken = accessToken;
        this.attributes = attributes;
        this.nameAttributeKey = nameAttributeKey;
        this.name = name;
        this.nickname = nickname;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.providerId = providerId;
        this.provider = provider;
    }
    
    public static OAuth2UserInfo of(
        ProviderType provider,
        String accessToken,
        String userNameAttributeName,
        Map<String, Object> attributes
    ) {
        return switch (provider) {
            case GOOGLE -> ofGoogle(userNameAttributeName, accessToken, attributes);
            case NAVER -> ofNaver(userNameAttributeName, accessToken, attributes);
            case KAKAO -> ofKakao(userNameAttributeName, accessToken, attributes);
            default -> throw new IllegalArgumentException("Invalid Provider Type.");
        };
    }
    
    private static OAuth2UserInfo ofGoogle(
        String userNameAttributeName,
        String accessToken,
        Map<String, Object> attributes
    ) {
        return OAuth2UserInfo.builder()
            .accessToken(accessToken)
            .name((String) attributes.get("name"))
            .email((String) attributes.get("email"))
            .phoneNumber((String) attributes.get("phone_number"))
            .providerId((String) attributes.get("id"))
            .provider(ProviderType.GOOGLE)
            .attributes(attributes)
            .nameAttributeKey(userNameAttributeName)
            .build();
    }
    
    private static OAuth2UserInfo ofNaver(
        String userNameAttributeName,
        String accessToken,
        Map<String, Object> attributes
    ) {
        Map<String, Object> response = (Map<String, Object>) attributes.get("response");
        return OAuth2UserInfo.builder()
            .accessToken(accessToken)
            .name((String) response.get("name"))
            .email((String) response.get("email"))
            .phoneNumber((String) response.get("phone_number"))
            .providerId((String) response.get("id"))
            .provider(ProviderType.NAVER)
            .attributes(response)
            .nameAttributeKey(userNameAttributeName)
            .build();
    }
    
    private static OAuth2UserInfo ofKakao(
        String userNameAttributeName,
        String accessToken,
        Map<String, Object> attributes
    ) {
        Map<String, Object> kakaoAccount = (Map<String, Object>) attributes.get("kakao_account");
        Map<String, Object> profile = (Map<String, Object>) kakaoAccount.get("profile");
        String nickname = (String) profile.get("nickname");
        if (nickname == null) {
            nickname = "";
        }
        String email = (String) kakaoAccount.get("email");
        if (email == null) {
            email = "";
        }
        String phoneNumber = (String) kakaoAccount.get("phone_number");
        if (phoneNumber == null) {
            phoneNumber = "";
        }
        return OAuth2UserInfo.builder()
            .accessToken(accessToken)
            .name(nickname)
            .email(email)
            .phoneNumber(phoneNumber)
            .providerId(String.valueOf(attributes.get("id")))
            .provider(ProviderType.KAKAO)
            .attributes(attributes)
            .nameAttributeKey(userNameAttributeName)
            .build();
    }
    
    // Member, OAuthMember 엔티티를 생성하는 로직
    // 초기 권한, 티켓 수 등 비즈니스 로직에 맞게 수정 필요
//    public Member toMemberEntity() {
//        return new Member(name, "01000000000", LoginType.OAUTH);
//    }

//    public OAuthMember toOauthMemberEntity(Member member) {
//        return new OAuthMember(member.getNickname(), member.getPhoneNumber(), provider, providerId);
//    }

//    public OAuthMember toOauthMemberEntity(String name, String nickname, String phoneNumber) {
//        return new OAuthMember(name, nickname, phoneNumber, email, provider, providerId);
//    }
}