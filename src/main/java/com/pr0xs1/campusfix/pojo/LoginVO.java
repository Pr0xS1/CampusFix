package com.pr0xs1.campusfix.pojo;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 登录成功返回体（POST /auth/login）
 * <p>
 * 比 EmpInfoVO 只多一个 token。前端拿到后整体塞进 localStorage：
 * <pre>
 * localStorage.setItem('cf_token', user.token)
 * localStorage.setItem('cf_user', JSON.stringify(user))
 * </pre>
 * 所以除了 token 之外的字段都要能被前端直接当用户信息用，别再让前端自己去查一遍。
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LoginVO extends EmpInfoVO {

    /**
     * JWT，前端放请求头 Authorization: Bearer xxx
     * <p>
     * GET /auth/me 返回的是父类 EmpInfoVO，天然没有这个字段——
     * 这正是拆两个类的原因：me 不该下发 token，复用同一个类就只能留个 null，
     * 而项目约定是"空值返回 null 不省略字段"，那个 null 会一直挂在响应里干扰前端判断。
     */
    private String token;
}
