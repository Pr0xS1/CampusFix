package com.pr0xs1.campusfix.interceptor;

import com.pr0xs1.campusfix.common.BaseContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 临时身份拦截器
 * <p>
 * 正式方案是校验 JWT 后把 id / role 放进 BaseContext。JWT 还没做，
 * 这里先从请求头 X-Emp-Id、X-Role 取，让"不能删自己""无权改他人密码"
 * 这类校验现在就能跑通、能测。
 * <p>
 * 换成 JWT 时只改这个类：解析 token、验签、取 id/role，然后 set 进 BaseContext。不用改业务代码。
 * <p>
 * 注意：不传这两个头不代表通过鉴权，只代表"没有身份"，需要身份的接口会明确报错。
 */
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        BaseContext.setEmpId(readInt(request.getHeader("X-Emp-Id")));
        BaseContext.setRole(readInt(request.getHeader("X-Role")));
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        BaseContext.clear();
    }

    private Integer readInt(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
