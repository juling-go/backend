package org.julinggo.julinggo.global.auth.service;

import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.julinggo.julinggo.domain.user.repository.UserRepository;
import org.julinggo.julinggo.global.infra.redis.service.RedisService;
import org.julinggo.julinggo.global.jwt.JwtUtil;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    
    private final RedisService redisService; // 주입
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil; // 만료 시간 가져오기 위해 필요
    private final ObjectMapper objectMapper; // JSON 직렬화/역직렬화
    
    private static final String REFRESH_TOKEN_KEY_PREFIX = "rt:";
    private static final String REFRESH_TOKEN_FOR_USER_PREFIX = "user-rt:";
    
    private String getKeyForUser(Long memberId) {
        return REFRESH_TOKEN_FOR_USER_PREFIX + memberId;
    }
    
    /**
     * 사용자의 현재 유효한 리프레시 토큰을 Redis에 저장합니다. 기존 토큰이 있으면 덮어씁니다.
     *
     * @param memberId     사용자 ID
     * @param refreshToken JWT 리프레시 토큰 문자열
     */
    public void saveRefreshToken(Long memberId, String refreshToken) {
        String key = getKeyForUser(memberId);
        Duration duration = Duration.ofMillis(jwtUtil.getRefreshTokenExpirationMs());
        redisService.setValues(key, refreshToken, duration);
    }
    
    /**
     * Redis에서 사용자의 리프레시 토큰을 가져옵니다.
     *
     * @param memberId 사용자 ID
     * @return 저장된 리프레시 토큰 JWT 문자열, 없으면 "false" (RedisService 스펙에 따름)
     */
    public String getRefreshTokenForUser(Long memberId) {
        String key = getKeyForUser(memberId);
        return redisService.getValues(key);
    }
    
    /**
     * 제공된 리프레시 토큰이 Redis에 저장된 사용자의 현재 토큰과 일치하는지 확인합니다.
     *
     * @param memberId               사용자 ID
     * @param refreshTokenToValidate 검증할 리프레시 토큰 JWT 문자열
     * @return 일치하면 true, 아니거나 Redis에 없으면 false
     */
    public boolean validateStoredRefreshToken(Long memberId, String refreshTokenToValidate) {
        String storedToken = getRefreshTokenForUser(memberId);
        // RedisService.checkExistsValue는 "false"가 아니면 true를 반환
        return redisService.checkExistsValue(storedToken)
            && storedToken.equals(refreshTokenToValidate);
    }
    
    /**
     * 사용자의 리프레시 토큰을 Redis에서 삭제합니다 (로그아웃 등).
     *
     * @param memberId 사용자 ID
     */
    public void deleteRefreshTokenForUser(Long memberId) {
        String key = getKeyForUser(memberId);
        redisService.deleteValues(key);
    }
}