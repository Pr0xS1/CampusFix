package com.pr0xs1.campusfix.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 签发与解析
 * <p>
 * 用 jjwt 0.13.0。注意这是 0.12+ 的新 API，和老教程里的写法不兼容：
 * <ul>
 *   <li>{@code setExpiration(...)} 已删除，改成 {@code expiration(...)}</li>
 *   <li>{@code signWith(SignatureAlgorithm.HS256, "字符串")} 那个重载会把入参当 Base64 解码，
 *       长度不对就抛解码异常、解出来不足 32 字节就抛 WeakKeyException。这里一律用 SecretKey</li>
 * </ul>
 * <p>
 * 做成 Bean 而不是像 {@code Md5Util} 那样用静态方法：密钥和有效期来自配置文件，
 * 静态字段拿不到注入的值。
 */
@Component
public class JwtUtil {

    /** claims 的 key，统一放常量，避免各处手写字符串拼错还查不出来 */
    public static final String CLAIM_ID = "id";
    public static final String CLAIM_USERNAME = "username";
    public static final String CLAIM_ROLE = "role";

    private final SecretKey key;
    private final Duration expire;

    /**
     * 密钥短于 32 字节时直接启动失败。
     * <p>
     * 不这么做的话，配置写错要等到第一次登录、第一次调 signWith 才抛 WeakKeyException，
     * 那时候更容易误判成"登录接口有 bug"。启动就报，改配置一目了然。
     */
    public JwtUtil(@Value("${campusfix.jwt.secret}") String secret,
                   @Value("${campusfix.jwt.expire:24h}") Duration expire) {
        byte[] bytes = secret == null ? new byte[0] : secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException(
                    "campusfix.jwt.secret 至少需要 32 个字符（HS256 要求 256 位密钥），当前只有 "
                            + bytes.length + " 个");
        }
        this.key = Keys.hmacShaKeyFor(bytes);
        this.expire = expire;
    }

    /**
     * 签发 token
     *
     * @param empId    员工 id，放进 claims，拦截器解析后塞进 BaseContext
     * @param username 登录名，同时作为 sub
     * @param role     角色，免得到 Service 里为了判断权限再查一次库
     */
    public String createToken(Integer empId, String username, Integer role) {
        Date now = new Date();
        Map<String, Object> claims = new HashMap<>();
        claims.put(CLAIM_ID, empId);
        claims.put(CLAIM_USERNAME, username);
        claims.put(CLAIM_ROLE, role);

        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expire.toMillis()))
                .signWith(key)
                .compact();
    }

    /**
     * 解析并验签，同时校验过期时间。
     * <p>
     * 这里不吞异常。过期、签名不对、格式不对分别抛
     * ExpiredJwtException / SignatureException / MalformedJwtException，
     * 都由调用方（拦截器）决定返回什么提示——工具类不该替业务决定文案。
     *
     * @throws io.jsonwebtoken.JwtException token 无效
     */
    public Claims parse(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 从 claims 取员工 id
     * <p>
     * JSON 里的数字反序列化回来可能是 Integer 也可能是 Long（取大值时），
     * 直接强转 (Integer) 会 ClassCastException，统一走 toString 再解析。
     */
    public Integer getEmpId(Claims claims) {
        return toInt(claims.get(CLAIM_ID));
    }

    /** 从 claims 取角色 */
    public Integer getRole(Claims claims) {
        return toInt(claims.get(CLAIM_ROLE));
    }

    /** 从 claims 取登录名 */
    public String getUsername(Claims claims) {
        Object value = claims.get(CLAIM_USERNAME);
        return value == null ? null : value.toString();
    }

    /** token 有效期，单位秒；前端可以用它算什么时候该跳登录页 */
    public long getExpireSeconds() {
        return expire.toSeconds();
    }

    private Integer toInt(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        try {
            return Integer.valueOf(value.toString().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
