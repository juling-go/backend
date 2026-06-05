package org.julinggo.julinggo.global.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.julinggo.julinggo.domain.user.entity.RoleType;
import org.julinggo.julinggo.domain.user.entity.UserDetailsImpl;
import org.julinggo.julinggo.global.auth.dto.LoginRequestDto;
import org.julinggo.julinggo.global.jwt.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import tools.jackson.databind.ObjectMapper;

@Slf4j(topic = "로그인 및 JWT 생성")
public class JwtAuthenticationFilter extends UsernamePasswordAuthenticationFilter {
    
    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
        setFilterProcessesUrl("/api/v1/login");
    }
    
    @Override
    public Authentication attemptAuthentication(
        HttpServletRequest request,
        HttpServletResponse response
    ) throws AuthenticationException {
        try {
            LoginRequestDto requestDto = objectMapper.readValue(request.getInputStream(), LoginRequestDto.class);
            
            return getAuthenticationManager().authenticate(
                new UsernamePasswordAuthenticationToken(
                    requestDto.getEmail(),
                    requestDto.getPassword(),
                    null
                )
            );
        } catch (IOException e) {
            log.error(e.getMessage());
            throw new RuntimeException(e.getMessage());
        }
    }
    
    @Override
    protected void successfulAuthentication(
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain chain,
        Authentication authResult
    ) throws IOException, ServletException {
        UserDetailsImpl userDetails = (UserDetailsImpl) authResult.getPrincipal();
        RoleType role;
        
        if (userDetails != null) {
            role = userDetails.getRole();
        } else {
            throw new IllegalStateException("User or Admin not found");
        }
        
        // AccessToken 생성
        String accessToken = jwtUtil.generateAccessToken(userDetails);
        response.addHeader(JwtUtil.AUTHORIZATION_HEADER, accessToken);
        
        // RefreshToken 생성
        String refreshToken = jwtUtil.generateRefreshToken(userDetails);
        
        // 응답에 map형식으로 AccessToken, RefreshToken 추가
        setTokenResponse(response, accessToken, refreshToken, userDetails);
    }
    
    private void setTokenResponse(
        HttpServletResponse response, String accessToken, String refreshToken,
        UserDetailsImpl userDetails
    ) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_OK);
        response.addHeader(JwtUtil.AUTHORIZATION_HEADER, accessToken);
        
        Map<String, Object> result = new HashMap<>();
        result.put("accessToken", accessToken);
        result.put("refreshToken", refreshToken);
        result.put("userId", userDetails.getId());
        result.put("username", userDetails.getEmail());
        
        ResponseEntity<Map<String, Object>> responseEntity = ResponseEntity.ok(result);
        response.getWriter().println(objectMapper.writeValueAsString(responseEntity.getBody()));
    }
    
    @Override
    protected void unsuccessfulAuthentication(
        HttpServletRequest request,
        HttpServletResponse response,
        AuthenticationException failed
    ) {
        response.setStatus(401);
    }
}
