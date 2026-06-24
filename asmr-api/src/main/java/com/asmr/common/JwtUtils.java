package com.asmr.common;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类
 * 用于生成和解析 JWT Token
 *
 * @author asmr-team
 */
@Slf4j
@Component
public class JwtUtils {

    /** JWT 密钥 */
    @Value("${jwt.secret}")
    private String secret;

    /** Access Token 过期时间(毫秒) */
    @Value("${jwt.access-token-expiration}")
    private long accessTokenExpiration;

    /** Refresh Token 过期时间(毫秒) */
    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    /** Token 类型: Access */
    private static final String TOKEN_TYPE_ACCESS = "access";

    /** Token 类型: Refresh */
    private static final String TOKEN_TYPE_REFRESH = "refresh";

    /** Claim 键: 用户ID */
    private static final String CLAIM_USER_ID = "userId";

    /** Claim 键: Token 类型 */
    private static final String CLAIM_TOKEN_TYPE = "tokenType";

    /**
     * 获取签名密钥
     *
     * @return SecretKey
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成 Access Token
     *
     * @param userId 用户ID
     * @return Access Token 字符串
     */
    public String generateAccessToken(Long userId) {
        return generateToken(userId, TOKEN_TYPE_ACCESS, accessTokenExpiration);
    }

    /**
     * 生成 Refresh Token
     *
     * @param userId 用户ID
     * @return Refresh Token 字符串
     */
    public String generateRefreshToken(Long userId) {
        return generateToken(userId, TOKEN_TYPE_REFRESH, refreshTokenExpiration);
    }

    /**
     * 生成 JWT Token
     *
     * @param userId     用户ID
     * @param tokenType  Token 类型
     * @param expiration 过期时间(毫秒)
     * @return Token 字符串
     */
    private String generateToken(Long userId, String tokenType, long expiration) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(CLAIM_USER_ID, userId);
        claims.put(CLAIM_TOKEN_TYPE, tokenType);

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(String.valueOf(userId))
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 解析 Token
     *
     * @param token Token 字符串
     * @return Claims 对象
     */
    public Claims parseToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            log.error("解析Token失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 从 Token 中获取用户ID
     *
     * @param token Token 字符串
     * @return 用户ID, 解析失败返回 null
     */
    public Long getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        if (claims == null) {
            return null;
        }
        Object userIdObj = claims.get(CLAIM_USER_ID);
        if (userIdObj instanceof Integer) {
            return ((Integer) userIdObj).longValue();
        } else if (userIdObj instanceof Long) {
            return (Long) userIdObj;
        }
        return null;
    }

    /**
     * 从 Token 中获取 Token 类型
     *
     * @param token Token 字符串
     * @return Token 类型, 解析失败返回 null
     */
    public String getTokenTypeFromToken(String token) {
        Claims claims = parseToken(token);
        if (claims == null) {
            return null;
        }
        return (String) claims.get(CLAIM_TOKEN_TYPE);
    }

    /**
     * 判断 Token 是否已过期
     *
     * @param token Token 字符串
     * @return true=已过期, false=未过期
     */
    public boolean isTokenExpired(String token) {
        Claims claims = parseToken(token);
        if (claims == null) {
            return true;
        }
        return claims.getExpiration().before(new Date());
    }

    /**
     * 验证 Token 是否有效
     *
     * @param token Token 字符串
     * @return true=有效, false=无效
     */
    public boolean validateToken(String token) {
        Claims claims = parseToken(token);
        return claims != null && !isTokenExpired(token);
    }
}
