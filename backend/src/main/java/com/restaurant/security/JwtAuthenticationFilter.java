package com.restaurant.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * JWT 认证过滤器
 * 拦截所有请求，解析请求头中的 Token 并设置认证信息
 * 仅对管理后台接口（/api/admin/**）生效，用户端/商家端/配送端接口不使用此过滤器
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Value("${jwt.prefix}")
    private String tokenPrefix;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    /**
     * 过滤请求，提取并验证 JWT Token
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // 只处理管理后台的接口（其他端有自己的认证方式）
        String requestURI = request.getRequestURI();
        if (!requestURI.startsWith("/api/admin/")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 从请求头中提取 Token
        String token = getTokenFromRequest(request);

        if (StringUtils.hasText(token)) {
            try {
                // 从 Token 中提取用户名
                String username = jwtUtil.extractUsername(token);

                // 如果当前 SecurityContext 中没有认证信息，则进行认证
                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    // 验证 Token 是否有效
                    if (jwtUtil.validateToken(token, username)) {
                        // 获取用户角色
                        String role = jwtUtil.extractUserRole(token);
                        Long userId = jwtUtil.extractUserId(token);

                        // 将角色转换为 Spring Security 的权限格式（如 ROLE_ADMIN）
                        List<SimpleGrantedAuthority> authorities = Collections.singletonList(
                                new SimpleGrantedAuthority("ROLE_" + role)
                        );

                        // 创建认证对象并设置到 SecurityContext
                        // 使用 userId 作为 principal（Long 类型），以便 AuthServiceImpl 可以正确获取
                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(userId, null, authorities);
                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }
            } catch (Exception e) {
                // Token 解析失败，不中断请求流程（交由全局异常处理器处理）
                logger.error("JWT 认证失败: " + e.getMessage());
            }
        }

        // 继续过滤器链
        filterChain.doFilter(request, response);
    }

    /**
     * 从请求头中提取 Token
     * 请求头格式：Authorization: Bearer <token>
     */
    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(tokenPrefix)) {
            return bearerToken.substring(tokenPrefix.length());
        }
        return null;
    }
}
