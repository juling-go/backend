package org.julinggo.julinggo.global.auth.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class SocialLoginRequestDto {
    
    private String accessToken; // RN 앱에서 받은 Provider의 Access Token
}
