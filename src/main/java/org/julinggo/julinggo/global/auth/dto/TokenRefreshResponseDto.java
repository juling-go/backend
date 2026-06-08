package org.julinggo.julinggo.global.auth.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class TokenRefreshResponseDto {
    
    public String accessToken;
    public String refreshToken;
    @Builder.Default
    public String tokenType = "Bearer";
    
    public static TokenRefreshResponseDto from(String accessToken, String refreshToken) {
        return TokenRefreshResponseDto.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken)
            .build();
    }
}
