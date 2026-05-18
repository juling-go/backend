package org.julinggo.julinggo.global.auth.controller;

import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.julinggo.julinggo.global.auth.dto.SocialLoginRequestDto;
import org.julinggo.julinggo.global.auth.service.AuthService;
import org.julinggo.julinggo.global.common.response.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthService authService;
    
    // POST /api/v1/auth/{provider}/login : 앱에서의 OAuth 로그인 및 회원가입 기능
    @PostMapping("/{provider}/login")
    public ResponseEntity<?> socialLoginForApp(
        @PathVariable String provider,
        @RequestBody SocialLoginRequestDto socialLoginRequestDto
    ) {
        String serviceJwt = authService.socialLogin(provider.toLowerCase(), socialLoginRequestDto.getAccessToken());
        
        // JWT를 JSON 형태로 반환
        return ResponseEntity.ok(ApiResponse.success(Map.of("accessToken", serviceJwt)));
//        return ResponseEntity.ok(Map.of("accessToken", serviceJwt));
    }
    
}
