package org.julinggo.julinggo.global.auth.service;

import java.util.Map;
import org.julinggo.julinggo.domain.user.entity.ProviderType;
import org.julinggo.julinggo.global.auth.entity.OAuth2UserInfo;
import org.julinggo.julinggo.global.exception.BusinessException;
import org.julinggo.julinggo.global.exception.ErrorCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;


@Component
public class NaverTokenVerifier {
    
    @Value("${spring.security.oauth2.client.provider.naver.user-info-uri}")
    private String userInfoUrl;
    
    public OAuth2UserInfo verify(String accessToken) {
        RestTemplate restTemplate = new RestTemplate();
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);
        
        HttpEntity<String> entity = new HttpEntity<>(headers);
        
        try {
            // Naver에 사용자 정보 요청
            ResponseEntity<Map> response = restTemplate.exchange(
                userInfoUrl,
                HttpMethod.GET,
                entity,
                Map.class
            );
            
            Map<String, Object> attributes = response.getBody();
            if (attributes == null || !"00".equals(attributes.get("resultcode"))) {
                throw new BusinessException(ErrorCode.INVALID_OAUTH_ACCESS_TOKEN, "Invalid Naver access token or API call failed.");
            }
            
            // 받아온 정보로 OAuth2UserInfo 객체 생성
            return OAuth2UserInfo.of(ProviderType.NAVER, "id", accessToken, attributes);
            
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.VERIFY_FAILED_OAUTH_ACCESS_TOKEN,
                "Failed to verify Naver access token." + e.getMessage());
        }
    }
}
