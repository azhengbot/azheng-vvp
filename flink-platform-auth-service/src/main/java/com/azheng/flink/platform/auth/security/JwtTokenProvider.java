package com.azheng.flink.platform.auth.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * JWT令牌提供者
 * 负责JWT令牌的生成、验证和解析
 */
@Slf4j
@Component
public class JwtTokenProvider {
    
    private final SecretKey secretKey;
    private final long validityInMilliseconds;
    private final long refreshValidityInMilliseconds;
    
    public JwtTokenProvider(
            @Value("${app.jwt.secret:flink-platform-secret-key-for-jwt-token-generation-and-validation}") String secret,
            @Value("${app.jwt.expiration:3600000}") long validityInMilliseconds,
            @Value("${app.jwt.refresh-expiration:86400000}") long refreshValidityInMilliseconds) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes());
        this.validityInMilliseconds = validityInMilliseconds; // 1小时
        this.refreshValidityInMilliseconds = refreshValidityInMilliseconds; // 24小时
    }
    
    /**
     * 创建访问令牌
     */
    public String createToken(Authentication authentication) {
        String username = authentication.getName();
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());
        
        return createToken(username, roles, validityInMilliseconds);
    }
    
    /**
     * 创建刷新令牌
     */
    public String createRefreshToken(String username) {
        return createToken(username, List.of(), refreshValidityInMilliseconds);
    }
    
    /**
     * 创建令牌的通用方法
     */
    private String createToken(String username, List<String> roles, long validity) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + validity);
        
        JwtBuilder builder = Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(secretKey);
        
        if (!roles.isEmpty()) {
            builder.claim("roles", roles);
        }
        
        return builder.compact();
    }
    
    /**
     * 验证令牌
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (ExpiredJwtException e) {
            log.warn("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.warn("JWT token is unsupported: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.warn("JWT token is malformed: {}", e.getMessage());
        } catch (SecurityException e) {
            log.warn("JWT signature validation failed: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.warn("JWT token compact of handler are invalid: {}", e.getMessage());
        }
        return false;
    }
    
    /**
     * 从令牌中获取用户名
     */
    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        
        return claims.getSubject();
    }
    
    /**
     * 从令牌中获取角色列表
     */
    @SuppressWarnings("unchecked")
    public List<String> getRolesFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        
        return claims.get("roles", List.class);
    }
    
    /**
     * 获取令牌过期时间
     */
    public Date getExpirationFromToken(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        
        return claims.getExpiration();
    }
    
    /**
     * 检查令牌是否即将过期（15分钟内）
     */
    public boolean isTokenExpiringSoon(String token) {
        Date expiration = getExpirationFromToken(token);
        Date now = new Date();
        long timeUntilExpiration = expiration.getTime() - now.getTime();
        return timeUntilExpiration < 900000; // 15分钟
    }
}