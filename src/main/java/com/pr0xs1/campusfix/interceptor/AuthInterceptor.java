package com.pr0xs1.campusfix.interceptor;

import com.pr0xs1.campusfix.common.BaseContext;
import com.pr0xs1.campusfix.exception.BusinessException;
import com.pr0xs1.campusfix.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录态拦截器
 * <p>
 * 从请求头 {@code Authorization: Bearer <token>} 取 JWT，验签通过后把
 * id / role 放进 {@link BaseContext}，业务层照旧 {@code BaseContext.getEmpId()} 取，
 * 一行都不用改。
 * <p>
 * 校验失败直接抛 {@link BusinessException}，由 GlobalExceptionHandler 统一转成
 * {@code {"code":0,"msg":"..."}}。拦截器里手写 response JSON 的话，等于把
 * 统一响应的格式复制了一份，以后改 Result 结构要改两处。
 * <p>
 * 做成 Bean 而不是 new：需要注入 {@link JwtUtil} 拿密钥配置。
 * <p>
 * 不校验的不代表安全，只代表"这个接口允许匿名"：目前只有登录、静态资源、/error。
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private static final String HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 跨域预检请求不带 Authorization 头，拦下来会让所有跨域调用直接 401。
        // 真正的业务请求还会再来一次，那时才校验
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }

        // Tomcat 复用线程，上一个请求若在 afterCompletion 之前就异常退出，
        // ThreadLocal 里可能还留着别人的 id，这里先兜一次底
        BaseContext.clear();

        String token = resolveToken(request);
        if (token == null) {
            throw new BusinessException("未登录，请先登录");
        }

        Claims claims;
        try {
            claims = jwtUtil.parse(token);   // 验签 + 过期校验一起做
        } catch (ExpiredJwtException e) {
            // 过期单独给文案，前端收到这句才会跳登录页而不是弹"凭证无效"
            throw new BusinessException("登录已过期，请重新登录");
        } catch (JwtException | IllegalArgumentException e) {
            // 签名不对、格式不是 JWT、内容被改过
            throw new BusinessException("登录凭证无效，请重新登录");
        }

        BaseContext.setEmpId(jwtUtil.getEmpId(claims));
        BaseContext.setRole(jwtUtil.getRole(claims));
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        BaseContext.clear();
    }

    /**
     * 取 token，同时兼容不带 Bearer 前缀的写法（有些前端图省事直接放 token 值）
     */
    private String resolveToken(HttpServletRequest request) {
        String header = request.getHeader(HEADER);
        if (header == null || header.isBlank()) {
            return null;
        }
        String value = header.trim();
        // regionMatches 忽略大小写：规范是 Bearer，但实际会有人写 bearer
        if (value.length() > BEARER_PREFIX.length()
                && value.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
            value = value.substring(BEARER_PREFIX.length()).trim();
        }
        return value.isEmpty() ? null : value;
    }
}
