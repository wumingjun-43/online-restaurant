package com.restaurant.config;

import com.restaurant.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Spring Security 配置类
 * 管理后台接口使用 JWT + Spring Security 进行认证和授权
 * 用户端/商家端/配送端接口由各自的拦截器处理，不走 Spring Security
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity                    // 启用方法级别的权限控制（@PreAuthorize）
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    /**
     * 配置安全过滤器链
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 禁用 CSRF（JWT 无状态，不需要 CSRF 保护）
            .csrf(csrf -> csrf.disable())
            // 配置 CORS 跨域
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            // 配置会话管理为无状态（不创建 HttpSession）
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // 配置请求授权规则
            .authorizeHttpRequests(auth -> auth
                // 公开接口：无需认证即可访问
                .requestMatchers(
                    "/health",                      // 健康检查
                    "/admin/auth/login",          // 管理员登录
                    "/admin/auth/logout",         // 管理员登出
                    "/admin/auth/info",           // 获取管理员信息
                    "/doc.html",                  // Knife4j 文档页面
                    "/doc.css",
                    "/swagger-resources/**",
                    "/v2/api-docs/**",
                    "/webjars/**",
                    "/druid/**",                  // Druid 监控
                    "/upload/**",                 // 文件上传
                    "/payment/**",                // 支付回调接口
                    "/user/**",                   // 用户端所有接口
                    "/merchant/**",               // 商家端所有接口
                        "/static/**", "/public/**",
                    "/delivery/**",               // 配送端所有接口
                    "/public/**",                 // 公开接口
                    "/websocket/**",              // WebSocket 端点
                    "/sockjs/**"                 // SockJS 回退端点
                ).permitAll()
                // 其余所有管理后台接口需要认证
                .requestMatchers("/api/admin/**").authenticated()
                // 默认需要认证
                .anyRequest().authenticated()
            );

        // 添加 JWT 过滤器到 UsernamePasswordAuthenticationFilter 之前
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * 配置密码编码器（BCrypt 安全哈希算法）
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * 配置 AuthenticationManager（用于登录时生成 Token）
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * 配置 CORS 跨域资源共享
     * 允许前端不同域名（如 localhost:5173）访问后端
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // 允许的源（前端地址），生产环境应改为具体域名
        configuration.setAllowedOrigins(List.of(
            "http://localhost:5173",
            "http://localhost:3000",
            "http://localhost:8080"
        ));
        // 允许的请求方法
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        // 允许的请求头
        configuration.setAllowedHeaders(List.of("*"));
        // 允许携带凭证（Cookie）
        configuration.setAllowCredentials(true);
        // 预检缓存时间
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // 对所有 /api/** 路径应用跨域配置
        source.registerCorsConfiguration("/api/**", configuration);
        source.registerCorsConfiguration("/websocket/**", configuration);
        source.registerCorsConfiguration("/sockjs/**", configuration);
        return source;
    }
}
