package com.azheng.flink.platform.auth.controller;

import com.azheng.flink.platform.auth.dto.LoginRequest;
import com.azheng.flink.platform.auth.dto.LoginResponse;
import com.azheng.flink.platform.auth.dto.RefreshTokenRequest;
import com.azheng.flink.platform.auth.dto.RegisterRequest;
import com.azheng.flink.platform.auth.service.AuthService;
import com.azheng.flink.platform.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "认证管理", description = "用户认证和授权相关API")
public class AuthController {
    
    private final AuthService authService;
    
    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "使用用户名和密码进行登录认证")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.login(request);
            log.info("User logged in successfully: {}", request.getUsername());
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            log.warn("Login failed for user: {}, error: {}", request.getUsername(), e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("LOGIN_FAILED", "登录失败: " + e.getMessage()));
        }
    }
    
    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "注册新用户账号")
    public ResponseEntity<ApiResponse<LoginResponse>> register(@Valid @RequestBody RegisterRequest request) {
        try {
            LoginResponse response = authService.register(request);
            log.info("User registered successfully: {}", request.getUsername());
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            log.warn("Registration failed for user: {}, error: {}", request.getUsername(), e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("REGISTRATION_FAILED", "注册失败: " + e.getMessage()));
        }
    }
    
    @PostMapping("/refresh")
    @Operation(summary = "刷新令牌", description = "使用刷新令牌获取新的访问令牌")
    public ResponseEntity<ApiResponse<LoginResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        try {
            LoginResponse response = authService.refreshToken(request);
            return ResponseEntity.ok(ApiResponse.success(response));
        } catch (Exception e) {
            log.warn("Token refresh failed: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("TOKEN_REFRESH_FAILED", "令牌刷新失败: " + e.getMessage()));
        }
    }
    
    @PostMapping("/logout")
    @Operation(summary = "用户登出", description = "用户登出（客户端需要清除令牌）")
    public ResponseEntity<ApiResponse<Void>> logout(Authentication authentication) {
        if (authentication != null) {
            log.info("User logged out: {}", authentication.getName());
        }
        return ResponseEntity.ok(ApiResponse.success(null, "登出成功"));
    }
    
    @GetMapping("/me")
    @Operation(summary = "获取当前用户信息", description = "获取当前认证用户的基本信息")
    public ResponseEntity<ApiResponse<LoginResponse.UserInfo>> getCurrentUser(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("NOT_AUTHENTICATED", "用户未认证"));
        }
        
        try {
            String username = authentication.getName();
            // 这里可以从数据库获取更详细的用户信息
            LoginResponse.UserInfo userInfo = LoginResponse.UserInfo.builder()
                    .username(username)
                    .roles(authentication.getAuthorities().stream()
                            .map(auth -> auth.getAuthority())
                            .toList())
                    .build();
            
            return ResponseEntity.ok(ApiResponse.success(userInfo));
        } catch (Exception e) {
            log.error("Failed to get current user info: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("USER_INFO_FAILED", "获取用户信息失败"));
        }
    }
    
    @PostMapping("/validate")
    @Operation(summary = "验证令牌", description = "验证JWT令牌的有效性")
    public ResponseEntity<ApiResponse<Boolean>> validateToken(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                boolean isValid = authService.validateToken(token);
                return ResponseEntity.ok(ApiResponse.success(isValid));
            }
            return ResponseEntity.ok(ApiResponse.success(false));
        } catch (Exception e) {
            log.warn("Token validation failed: {}", e.getMessage());
            return ResponseEntity.ok(ApiResponse.success(false));
        }
    }
}