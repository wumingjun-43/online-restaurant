package com.restaurant.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JWT 工具类
 * 负责 JWT 令牌的生成、解析和验证
 * 支持为用户端、商家端、配送端和管理后台生成不同类型的 Token
 */
@Component
public class JwtUtil {

    /** JWT 签名密钥（从配置文件中读取） */
    @Value("${jwt.secret}")
    private String secret;

    /** Token 有效期（毫秒，默认24小时，从配置文件读取） */
    @Value("${jwt.expiration}")
    private long expiration;

    /**
     * 获取签名密钥对象
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 从 Token 中提取用户名（登录账号）
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * 从 Token 中提取用户ID
     */
    public Long extractUserId(String token) {
        String userId = extractAllClaims(token).get("userId").toString();
        return Long.parseLong(userId);
    }

    /**
     * 从 Token 中提取用户角色（USER/MERCHANT/RIDER/ADMIN）
     */
    public String extractUserRole(String token) {
        return extractAllClaims(token).get("role").toString();
    }

    /**
     * 从 Token 中提取过期时间
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * 从 Token 中提取任意自定义声明
     * @param token JWT令牌
     * @param claimsResolver 从 Claims 中提取值的函数
     * @param <T> 返回值类型
     * @return 提取的值
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * 解析并获取完整的 Claims 对象
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 检查 Token 是否已过期
     */
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * 生成 JWT Token
     * @param username 用户名（登录账号）
     * @param userId 用户ID
     * @param role 用户角色（USER/MERCHANT/RIDER/ADMIN）
     * @return 生成的 JWT Token 字符串
     */
    public String generateToken(String username, Long userId, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("role", role);
        return createToken(claims, username);
    }

    /**
     * 创建 Token（内部方法）
     */
    private String createToken(Map<String, Object> claims, String subject) {
        Date now = new Date();
        Date expirationDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(now)
                .expiration(expirationDate)
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * 验证 Token 是否有效
     * @param token Token 字符串
     * @param username 预期的用户名
     * @return 是否有效
     */
    public Boolean validateToken(String token, String username) {
        final String extractedUsername = extractUsername(token);
        return (extractedUsername.equals(username) && !isTokenExpired(token));
    }

    /**
     * 验证 Token 是否有效（不检查用户名）
     */
    public Boolean validateToken(String token) {
        return !isTokenExpired(token);
    }
}
