package com.pr0xs1.campusfix.controller;

import com.pr0xs1.campusfix.common.BaseContext;
import com.pr0xs1.campusfix.pojo.LoginParam;
import com.pr0xs1.campusfix.pojo.Result;
import com.pr0xs1.campusfix.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证：登录 / 登出 / 当前用户
 * <p>
 * 只有 /auth/login 在拦截器的白名单里，logout 和 me 都需要带 token。
 */
@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public Result login(@RequestBody LoginParam param) {
        return Result.success(authService.login(param));
    }

    /**
     * 登出
     * <p>
     * JWT 是无状态的，服务端没有会话可以销毁，token 在有效期内仍然能被验签通过。
     * 真正的"退出"是前端删掉 localStorage —— 这也是文档里写的做法。
     * <p>
     * 这里只记一条日志，方便以后排查"这个账号什么时候退的"。
     * 想做真正的服务端失效，得维护 token 黑名单（Redis + 过期时间），
     * 那是另一套东西，练手项目不做。
     */
    @PostMapping("/logout")
    public Result logout() {
        log.info("用户 {} 退出登录", BaseContext.getEmpId());
        return Result.success();
    }

    /**
     * 当前用户
     * <p>
     * 前端刷新页面后调一次，比直接读 localStorage 可靠：改了角色、被停用都能立刻反映出来。
     */
    @GetMapping("/me")
    public Result me() {
        return Result.success(authService.me());
    }
}
