package com.pr0xs1.campusfix.pojo;

import lombok.Data;

/**
 * 登录请求体（POST /auth/login）
 * <p>
 * 只有两个字段，没有用 {@code @Valid} 那套注解校验——项目没引
 * spring-boot-starter-validation，加了也不会生效，只会在 review 时误以为校验过了。
 * 长度规则写在 AuthServiceImpl.login 里，和 Emp 新增/修改的手写校验保持同一风格。
 * <p>
 * 密码是明文进内存再转 MD5 比对，所以这个类不要在任何地方打进日志。
 */
@Data
public class LoginParam {

    /** 登录用户名，3~20 字符 */
    private String username;

    /** 明文密码，6~20 字符；库里存的是 32 位小写 MD5 */
    private String password;
}
