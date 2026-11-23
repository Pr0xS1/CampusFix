package com.pr0xs1.campusfix.common;

/**
 * 当前登录用户上下文
 * <p>
 * 用 ThreadLocal 存，一次请求一个线程，Service 层直接 {@link #getEmpId()} 取，
 * 不用每个方法都从 Controller 往下传参数。
 * <p>
 * 现在还没有 JWT，由 {@code AuthInterceptor} 从请求头 X-Emp-Id / X-Role 里取。
 * 接入 JWT 后只需要改拦截器解析 token 那一段，Service 里的调用一行都不用动。
 */
public class BaseContext {

    private static final ThreadLocal<Integer> EMP_ID = new ThreadLocal<>();
    private static final ThreadLocal<Integer> ROLE = new ThreadLocal<>();

    private BaseContext() {
    }

    public static void setEmpId(Integer empId) {
        EMP_ID.set(empId);
    }

    public static Integer getEmpId() {
        return EMP_ID.get();
    }

    public static void setRole(Integer role) {
        ROLE.set(role);
    }

    public static Integer getRole() {
        return ROLE.get();
    }

    /**
     * 请求结束时必须清。
     * Tomcat 复用线程，不 remove 会把上一个请求的用户带到下一个请求里——串号
     */
    public static void clear() {
        EMP_ID.remove();
        ROLE.remove();
    }
}
