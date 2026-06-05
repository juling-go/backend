package org.julinggo.julinggo.global.auth.controller;

import io.jsonwebtoken.Claims;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.julinggo.julinggo.global.auth.dto.SocialLoginRequestDto;
import org.julinggo.julinggo.global.auth.dto.TokenRefreshRequestDto;
import org.julinggo.julinggo.global.auth.dto.TokenRefreshResponseDto;
import org.julinggo.julinggo.global.auth.service.AuthService;
import org.julinggo.julinggo.global.auth.service.RefreshTokenService;
import org.julinggo.julinggo.global.auth.service.UserDetailsServiceImpl;
import org.julinggo.julinggo.global.common.response.ApiResponse;
import org.julinggo.julinggo.global.exception.BusinessException;
import org.julinggo.julinggo.global.exception.ErrorCode;
import org.julinggo.julinggo.global.jwt.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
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
    private final JwtUtil jwtUtil;
    private final RefreshTokenService refreshTokenService;
    private final UserDetailsServiceImpl userDetailsService;
    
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
    
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<TokenRefreshResponseDto>> refreshToken(@RequestBody TokenRefreshRequestDto tokenRefreshRequestDto) {
        String requestRefreshToken = tokenRefreshRequestDto.getRefreshToken();
        
        if (requestRefreshToken == null
            || !jwtUtil.validateRefreshToken(requestRefreshToken)) {
            // 유효하지 않은 리프레시 토큰인 경우
            throw new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN);
            // return ResponseEntity.badRequest().body("Invalid Refresh Token");
        }
        
        Claims claims = jwtUtil.getClaimsFromRefreshToken(requestRefreshToken);
        Long userId = Long.parseLong(claims.getSubject());
        String username = claims.get("username", String.class);
        
        // Redis에 저장된 사용자의 현재 리프레시 토큰과 일치하는지 확인
        if (!refreshTokenService.validateStoredRefreshToken(userId, requestRefreshToken)) {
            // 이미 로그아웃 되었거나, 다른 곳에서 새 리프레시 토큰이 발급된 경우 등
            throw new BusinessException(ErrorCode.REFRESH_TOKEN_REVOKED);
//            return ResponseEntity.status(401)
//                .body("Refresh token is not valid or has been revoked.");
        }
        
        // 새 액세스 토큰 발급
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        Authentication authentication = new UsernamePasswordAuthenticationToken(
            userDetails, null, userDetails.getAuthorities());
        
        String newAccessToken = jwtUtil.generateAccessToken(authentication);
        
        // 리프레시 토큰 회전: 새 리프레시 토큰도 발급하고 Redis 업데이트
        String newRefreshToken = jwtUtil.generateRefreshToken(authentication);
        refreshTokenService.saveRefreshToken(userId, newRefreshToken);
        return ResponseEntity.ok(ApiResponse.success(TokenRefreshResponseDto.from(newAccessToken, newRefreshToken)));
//        return ResponseEntity.ok(TokenRefreshResponseDto.from(newAccessToken, newRefreshToken));
        
        // 여기서는 기존 리프레시 토큰을 유지하고 액세스 토큰만 재발급
        // return ResponseEntity.ok(TokenRefreshResponseDto.from(newAccessToken, requestRefreshToken));
    }
    
    
}
