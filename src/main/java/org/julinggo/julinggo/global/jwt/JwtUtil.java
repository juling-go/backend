package org.julinggo.julinggo.global.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import java.security.Key;
import java.util.Date;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.julinggo.julinggo.domain.user.entity.UserDetailsImpl;
import org.julinggo.julinggo.global.exception.BusinessException;
import org.julinggo.julinggo.global.exception.ErrorCode;
import org.julinggo.julinggo.global.infra.redis.service.RedisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class JwtUtil {
    
    private final Logger log = LoggerFactory.getLogger(JwtUtil.class);
    
    public static final String AUTHORIZATION_HEADER = "Authorization";
    public static final String AUTHORITIES_KEY = "auth";
    public static final String BEARER_PREFIX = "Bearer ";
    private static final String TOKEN_TYPE_CLAIM = "token_type";
    private static final String ACCESS_TOKEN_TYPE = "access_token";
    private static final String REFRESH_TOKEN_TYPE = "refresh_token";
    
    @Value("${spring.jwt.access-secret}") // 액세스 토큰용 시크릿키
    private String jwtAccessSecret;
    
    @Value("${spring.jwt.refresh-secret}") // 리프레시 토큰용 시크릿키 (액세스 토큰과 다르게 설정)
    private String jwtRefreshSecret;
    
    @Value("${spring.jwt.access-token-expiration-ms}")
    private long accessTokenExpirationMs;
    
    @Getter
    @Value("${spring.jwt.refresh-token-expiration-ms}")
    private long refreshTokenExpirationMs;
    
    private Key accessKey;
    private Key refreshKey;
    
    
    public final RedisService redisService;
    
    @PostConstruct
    public void init() {
        this.accessKey = Keys.hmacShaKeyFor(jwtAccessSecret.getBytes());
        this.refreshKey = Keys.hmacShaKeyFor(jwtRefreshSecret.getBytes());
    }
    
    public String generateAccessToken(Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + accessTokenExpirationMs);
        
        String authorities = authentication.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .collect(Collectors.joining(","));
        
        return Jwts.builder()
            .setSubject(Long.toString(userDetails.getId())) // memberId 저장
            .claim(AUTHORITIES_KEY, authorities) // 권한 정보 저장
            .claim(TOKEN_TYPE_CLAIM, ACCESS_TOKEN_TYPE)
            .claim("username", userDetails.getUsername()) // 사용자 식별자 (e.g., email)
            .setIssuedAt(now)
            .setExpiration(expiryDate)
            .signWith(accessKey, SignatureAlgorithm.HS256)
            .compact();
    }
    
    public String generateAccessToken(UserDetailsImpl userDetails) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + accessTokenExpirationMs);
        
        String authorities = userDetails.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .collect(Collectors.joining(","));
        
        return Jwts.builder()
            .setSubject(Long.toString(userDetails.getId())) // memberId 저장
            .claim(AUTHORITIES_KEY, authorities) // 권한 정보 저장
            .claim(TOKEN_TYPE_CLAIM, ACCESS_TOKEN_TYPE)
            .claim("username", userDetails.getUsername()) // 사용자 식별자 (e.g., email)
            .setIssuedAt(now)
            .setExpiration(expiryDate)
            .signWith(accessKey, SignatureAlgorithm.HS256)
            .compact();
    }
    
    public String generateAccessToken(Claims claims) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + accessTokenExpirationMs);
        
        String userId = claims.getSubject();
        String email = claims.get("username", String.class);
        String authorities = claims.get(AUTHORITIES_KEY, String.class);
        
        return Jwts.builder()
            .setSubject(userId) // memberId 저장
            .claim(AUTHORITIES_KEY, authorities) // 권한 정보 저장
            .claim(TOKEN_TYPE_CLAIM, ACCESS_TOKEN_TYPE)
            .claim("username", email) // 사용자 식별자 (e.g., email)
            .setIssuedAt(now)
            .setExpiration(expiryDate)
            .signWith(accessKey, SignatureAlgorithm.HS256)
            .compact();
    }
    
    public String generateRefreshToken(Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + refreshTokenExpirationMs);
        
        return Jwts.builder()
            .setSubject(Long.toString(userDetails.getId()))
            .claim(TOKEN_TYPE_CLAIM, REFRESH_TOKEN_TYPE)
            .setIssuedAt(now)
            .setExpiration(expiryDate)
            .signWith(refreshKey, SignatureAlgorithm.HS512)
            .compact();
    }
    
    public String generateRefreshToken(UserDetailsImpl userDetails) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + refreshTokenExpirationMs);
        
        return Jwts.builder()
            .setSubject(Long.toString(userDetails.getId()))
            .claim(TOKEN_TYPE_CLAIM, REFRESH_TOKEN_TYPE)
            .setIssuedAt(now)
            .setExpiration(expiryDate)
            .signWith(refreshKey, SignatureAlgorithm.HS512)
            .compact();
    }
    
    public Long getUserIdFromAccessToken(String token) {
        Claims claims = Jwts.parserBuilder()
            .setSigningKey(accessKey)
            .build()
            .parseClaimsJws(token)
            .getBody();
        return Long.parseLong(claims.getSubject());
    }
    
    public Long getUserIdFromRefreshToken(String token) {
        Claims claims = Jwts.parserBuilder()
            .setSigningKey(refreshKey)
            .build()
            .parseClaimsJws(token)
            .getBody();
        return Long.parseLong(claims.getSubject());
    }
    
    public String getUsernameFromAccessToken(String token) {
        Claims claims = Jwts.parserBuilder()
            .setSigningKey(accessKey)
            .build()
            .parseClaimsJws(token)
            .getBody();
        return claims.get("username", String.class);
    }
    
    /**
     * @param token 확인할 토큰
     * @return Boolean                  토큰의 valid 여부
     * @throws ExpiredJwtException      토큰이 만료된 경우
     * @throws UnsupportedJwtException  지원되지 않는 JWT 토큰인 경우
     * @throws MalformedJwtException    토큰 형식이 올바르지 않은 경우
     * @throws IllegalArgumentException JWT claims 문자열이 비어있는 경우
     * @throws BusinessException        통합 에러 처리
     */
    public boolean validateToken(String token, Key key, String expectedTokenType) {
        try {
            Jws<Claims> claimsJws = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token);
            
            String tokenType = claimsJws.getBody().get(TOKEN_TYPE_CLAIM, String.class);
            if (!expectedTokenType.equals(tokenType)) {
                throw new BusinessException(ErrorCode.INVALID_ACCESS_TOKEN, "Invalid token type");
            }
            return true;
        } catch (MalformedJwtException e) {
            throw new BusinessException(ErrorCode.MALFORMED_ACCESS_TOKEN, e.getMessage());
            // throw new MalformedJwtException("Malformed JWT Token", e);
        } catch (ExpiredJwtException e) {
            throw new BusinessException(ErrorCode.EXPIRED_ACCESS_TOKEN, e.getMessage());
            // throw new ExpiredJwtException(e.getHeader(), e.getClaims(), "Expired JWT Token", e);
        } catch (UnsupportedJwtException e) {
            throw new BusinessException(ErrorCode.UNSUPPORTED_ACCESS_TOKEN, e.getMessage());
            // throw new UnsupportedJwtException("Unsupported JWT Token", e);
        } catch (IllegalArgumentException e) {
            throw new BusinessException(ErrorCode.ILLEGAL_ARGUMENT_ACCESS_TOKEN, e.getMessage());
            // throw new IllegalArgumentException("JWT claims string is empty", e);
        } catch (SignatureException e) {
            throw new BusinessException(ErrorCode.INVALID_ACCESS_TOKEN);
        }
    }
    
    public boolean validateAccessToken(String authToken) {
        return validateToken(authToken, accessKey, ACCESS_TOKEN_TYPE);
    }
    
    public boolean validateRefreshToken(String authToken) {
        return validateToken(authToken, refreshKey, REFRESH_TOKEN_TYPE);
    }
    
    public Claims getClaimsFromAccessToken(String token) {
        return Jwts.parserBuilder()
            .setSigningKey(accessKey)
            .build()
            .parseClaimsJws(token)
            .getBody();
    }
    
    public Claims getClaimsFromRefreshToken(String token) {
        return Jwts.parserBuilder()
            .setSigningKey(refreshKey)
            .build()
            .parseClaimsJws(token)
            .getBody();
    }
    
    public String getRefreshToken(String email) {
        return redisService.getValues(email);
    }
    
    // header 에서 JWT 가져오기
    public String getJwtFromHeader(HttpServletRequest request) {
        String bearerToken = request.getHeader(AUTHORIZATION_HEADER);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(BEARER_PREFIX)) {
            return bearerToken.substring(7);
        }
        return null;
    }
    
    // 토큰 검증
    public Claims getUserInfoFromToken(String token) {
        return Jwts.parserBuilder()
            .setSigningKey(accessKey)
            .build()
            .parseClaimsJws(token)
            .getBody();
    }
    
    // 토큰 만료 확인
    public boolean isAccessTokenExpired(String accessToken) {
        try {
            Claims claims = Jwts.parserBuilder()
                .setSigningKey(accessKey)
                .build()
                .parseClaimsJws(accessToken)
                .getBody();
            Date expiration = claims.getExpiration();
            return expiration != null
                && expiration.after(new Date()); // 토큰 만료 시간과 현재 시간을 비교하여 유효 여부 반환
        } catch (ExpiredJwtException e) {
            return false; // 만료된 토큰
        } catch (JwtException e) {
            log.error("Invalid JWT token: {}", e.getMessage());
            return false; // 유효하지 않은 토큰
        }
    }
    
    // RefreshToken으로 AccessToken 재발급
    public String generateAccessTokenFromRefreshToken(String refreshToken) {
        // refreshToken에서 사용자 정보 추출
        Claims refreshTokenClaims = Jwts.parserBuilder().setSigningKey(refreshKey).build()
            .parseClaimsJws(refreshToken).getBody();
        
        // 새로운 accessToken 생성
        return generateAccessToken(refreshTokenClaims);
    }
}
