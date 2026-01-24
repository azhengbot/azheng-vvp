package com.azheng.flink.platform.auth.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * JWT令牌提供者测试
 */
class JwtTokenProviderTest {
    
    private JwtTokenProvider jwtTokenProvider;
    
    @BeforeEach
    void setUp() {
        jwtTokenProvider = new JwtTokenProvider(
                "test-secret-key-for-jwt-token-generation-and-validation",
                3600000L, // 1小时
                86400000L // 24小时
        );
    }
    
    @Test
    void shouldCreateAndValidateToken() {
        // Given
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                "testuser",
                "password",
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
        
        // When
        String token = jwtTokenProvider.createToken(authentication);
        
        // Then
        assertThat(token).isNotNull();
        assertThat(jwtTokenProvider.validateToken(token)).isTrue();
        assertThat(jwtTokenProvider.getUsernameFromToken(token)).isEqualTo("testuser");
        assertThat(jwtTokenProvider.getRolesFromToken(token)).containsExactly("ROLE_USER");
    }
    
    @Test
    void shouldCreateRefreshToken() {
        // Given
        String username = "testuser";
        
        // When
        String refreshToken = jwtTokenProvider.createRefreshToken(username);
        
        // Then
        assertThat(refreshToken).isNotNull();
        assertThat(jwtTokenProvider.validateToken(refreshToken)).isTrue();
        assertThat(jwtTokenProvider.getUsernameFromToken(refreshToken)).isEqualTo(username);
    }
    
    @Test
    void shouldRejectInvalidToken() {
        // Given
        String invalidToken = "invalid.token.here";
        
        // When & Then
        assertThat(jwtTokenProvider.validateToken(invalidToken)).isFalse();
    }
    
    @Test
    void shouldDetectExpiringSoonToken() {
        // Given - 创建一个即将过期的令牌（1秒过期时间）
        JwtTokenProvider shortLivedProvider = new JwtTokenProvider(
                "test-secret-key-for-jwt-token-generation-and-validation",
                1000L, // 1秒
                86400000L
        );
        
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                "testuser", "password", List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );
        
        String token = shortLivedProvider.createToken(authentication);
        
        // When & Then
        assertThat(shortLivedProvider.isTokenExpiringSoon(token)).isTrue();
    }
}