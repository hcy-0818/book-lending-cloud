package com.booklend.common.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

public class JwtUtil {

    private static final String SECRET = "book-lending-cloud-jwt-secret-key-2026-very-long";
    private static final SecretKey KEY = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    private static final long EXPIRE = 7 * 24 * 60 * 60 * 1000L; // 7天

    public static String generateToken(Long userId, String openid) {
        return Jwts.builder()
                .claims(Map.of("userId", userId, "openid", openid))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRE))
                .signWith(KEY)
                .compact();
    }

    public static String generateAdminToken(Long adminId, String username) {
        return Jwts.builder()
                .claims(Map.of("adminId", adminId, "username", username))
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRE))
                .signWith(KEY)
                .compact();
    }

    public static Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(KEY)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException e) {
            return null;
        }
    }

    public static Long getUserId(String token) {
        Claims claims = parseToken(token);
        if (claims == null) return null;
        Object userId = claims.get("userId");
        return userId != null ? Long.valueOf(userId.toString()) : null;
    }

    public static Long getAdminId(String token) {
        Claims claims = parseToken(token);
        if (claims == null) return null;
        Object adminId = claims.get("adminId");
        return adminId != null ? Long.valueOf(adminId.toString()) : null;
    }

    public static boolean isAdminToken(String token) {
        Claims claims = parseToken(token);
        return claims != null && claims.get("adminId") != null;
    }
}
