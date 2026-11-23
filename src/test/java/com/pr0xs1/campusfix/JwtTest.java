package com.pr0xs1.campusfix;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 签发与解析的最小验证，用来确认依赖版本和密钥配置没问题。
 * <p>
 * 这个类跑通之后，登录接口直接搬这里的写法即可。
 */
public class JwtTest {

    /**
     * 签名密钥：HS256 要求至少 256 位（32 字节），短了运行时会抛 WeakKeyException。
     * <p>
     * 这里写明文、用 Keys.hmacShaKeyFor 转成 SecretKey，不走 Base64。
     * 老写法 signWith(SignatureAlgorithm.HS256, "字符串") 会把入参当 Base64 解码，
     * 长度不是 4 的倍数、或者解码后不足 32 字节都会失败，别再用那个重载。
     * <p>
     * 正式项目要放到 application.yml 里，别提交进仓库。
     */
    private static final String SECRET = "campusfix-jwt-secret-2026-change-me-please";

    private SecretKey key() {
        return Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    public void testGenerateToken() {
        String token = Jwts.builder()
                .claims(buildClaims())
                .expiration(new Date(System.currentTimeMillis() + 1000L * 60 * 60 * 24))
                .signWith(key())
                .compact();

        System.out.println("token = " + token);
    }

    /**
     * 反向解析：确认签出来的 token 能被验签通过、claims 能取回来。
     * <p>
     * 只签发不解析等于没验——签名算法配错、密钥不一致，全靠这一步暴露。
     */
    @Test
    public void testParseToken() {
        String token = Jwts.builder()
                .claims(buildClaims())
                .expiration(new Date(System.currentTimeMillis() + 1000L * 60 * 60 * 24))
                .signWith(key())
                .compact();

        Claims parsed = Jwts.parser()
                .verifyWith(key())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        System.out.println("id = " + parsed.get("id")
                + ", username = " + parsed.get("username")
                + ", exp = " + parsed.getExpiration());
    }

    private Map<String, Object> buildClaims() {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", 1);
        claims.put("username", "admin");
        return claims;
    }
}
