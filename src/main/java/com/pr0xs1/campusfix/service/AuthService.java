package com.pr0xs1.campusfix.service;

import com.pr0xs1.campusfix.pojo.EmpInfoVO;
import com.pr0xs1.campusfix.pojo.LoginParam;
import com.pr0xs1.campusfix.pojo.LoginVO;

public interface AuthService {

    /**
     * 登录：校验账号密码，签发 JWT
     *
     * @return 用户信息 + token
     */
    LoginVO login(LoginParam param);

    /** 当前登录用户信息，不含 token */
    EmpInfoVO me();
}
