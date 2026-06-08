package org.julinggo.julinggo.global.auth.service;

import java.util.Map;
import org.julinggo.julinggo.domain.user.entity.ProviderType;
import org.julinggo.julinggo.global.auth.entity.OAuth2UserInfo;
import org.julinggo.julinggo.global.exception.BusinessException;
import org.julinggo.julinggo.global.exception.ErrorCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class GoogleTokenVerifier {
    
    private final Logger log = LoggerFactory.getLogger(GoogleTokenVerifier.class);
    
    @Value("${spring.security.oauth2.client.provider.google.user-info-uri}")
    private String tokenInfoUrl;
    
    public OAuth2UserInfo verify(String accessToken) {
        RestTemplate restTemplate = new RestTemplate();
        String url = tokenInfoUrl + "?access_token=" + accessToken;
        
        try {
            // Google에 토큰 정보 요청
            Map<String, Object> attributes = restTemplate.getForObject(url, Map.class);
            log.info("Google token verified with attributes: {}", attributes);
            String userNameAttributeName = "id";
            if (attributes == null || !attributes.containsKey(userNameAttributeName)) {
                throw new BusinessException(ErrorCode.INVALID_OAUTH_ACCESS_TOKEN, "Invalid Google access token or API call failed.");
            }
            
            return OAuth2UserInfo.of(ProviderType.GOOGLE, userNameAttributeName, accessToken, attributes);
            
        } catch (Exception e) {
            throw new BusinessException(ErrorCode.VERIFY_FAILED_OAUTH_ACCESS_TOKEN,
                "Failed to verify Google access token." + e.getMessage());
        }
    }
}