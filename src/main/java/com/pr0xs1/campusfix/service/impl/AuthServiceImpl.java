package com.pr0xs1.campusfix.service.impl;

import com.pr0xs1.campusfix.common.BaseContext;
import com.pr0xs1.campusfix.exception.BusinessException;
import com.pr0xs1.campusfix.mapper.EmpMapper;
import com.pr0xs1.campusfix.pojo.Emp;
import com.pr0xs1.campusfix.pojo.EmpInfoVO;
import com.pr0xs1.campusfix.pojo.LoginParam;
import com.pr0xs1.campusfix.pojo.LoginVO;
import com.pr0xs1.campusfix.service.AuthService;
import com.pr0xs1.campusfix.util.JwtUtil;
import com.pr0xs1.campusfix.util.Md5Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    /**
     * 账号不存在和密码错误共用一句提示。
     * <p>
     * 分开提示等于给了一个用户名字典：试到"密码错误"就说明这个账号真实存在。
     */
    private static final String MSG_BAD_CREDENTIALS = "用户名或密码错误";

    /** 账号停用的提示要和密码错误区分开，否则用户会一直重试密码 */
    private static final String MSG_DISABLED = "账号已停用，请联系管理员";

    @Autowired
    private EmpMapper empMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public LoginVO login(LoginParam param) {
        if (param == null) {
            throw new BusinessException("请求参数不能为空");
        }

        String username = blankToNull(param.getUsername());
        String password = blankToNull(param.getPassword());
        if (username == null || password == null) {
            throw new BusinessException("用户名和密码不能为空");
        }

        // 长度不符合规范时也报"用户名或密码错误"，不单独提示"用户名长度必须是 3~20"：
        // 登录接口的报错措辞会被拿去探测账号是否存在，规则本身前端表单已经拦过一遍了
        if (username.length() < 3 || username.length() > 20
                || password.length() < 6 || password.length() > 20) {
            throw new BusinessException(MSG_BAD_CREDENTIALS);
        }

        Emp emp = empMapper.getByUsername(username);
        if (emp == null || !Md5Util.matches(password, emp.getPassword())) {
            throw new BusinessException(MSG_BAD_CREDENTIALS);
        }

        // 状态判断放在密码校验之后：反过来的话，随便填个密码就能问出
        // "这个账号是不是被停用了"，等于泄露了账号是否存在
        if (emp.getStatus() != null && emp.getStatus() == 0) {
            throw new BusinessException(MSG_DISABLED);
        }

        // 用户信息和密码分两次查：Emp 里有 password，直接返回会把它带出去。
        // 这里走 EmpInfoVO 的 SQL，字段集合里压根没有密码
        EmpInfoVO info = empMapper.getInfoById(emp.getId());
        if (info == null) {
            throw new BusinessException("账号信息异常，请联系管理员");
        }

        String token = jwtUtil.createToken(emp.getId(), emp.getUsername(), emp.getRole());
        return toLoginVO(info, token);
    }

    @Override
    public EmpInfoVO me() {
        Integer empId = BaseContext.getEmpId();
        if (empId == null) {
            // 正常走不到：拦截器没解析出身份就已经把请求拦掉了，这里是兜底
            throw new BusinessException("未登录，请先登录");
        }

        // 先按主键查一次状态：JWT 是无状态的，管理员把账号停用后旧 token 在过期前仍然有效，
        // 只能靠这里发现。前端每次刷新页面都会调 me，等于一次轻量的在线校验
        Emp emp = empMapper.getById(empId);
        if (emp == null) {
            throw new BusinessException("账号不存在或已被删除");
        }
        if (emp.getStatus() != null && emp.getStatus() == 0) {
            throw new BusinessException(MSG_DISABLED);
        }

        EmpInfoVO info = empMapper.getInfoById(empId);
        if (info == null) {
            throw new BusinessException("账号信息异常，请联系管理员");
        }
        return info;
    }

    /**
     * EmpInfoVO → LoginVO
     * <p>
     * 没用 BeanUtils.copyProperties：两个类字段名完全一致，反射复制一旦哪天
     * 改了字段名会静默漏字段，而这里逐个 set，编译期就能发现。
     */
    private LoginVO toLoginVO(EmpInfoVO info, String token) {
        LoginVO vo = new LoginVO();
        vo.setId(info.getId());
        vo.setUsername(info.getUsername());
        vo.setName(info.getName());
        vo.setImage(info.getImage());
        vo.setRole(info.getRole());
        vo.setDeptId(info.getDeptId());
        vo.setDeptName(info.getDeptName());
        vo.setToken(token);
        return vo;
    }

    /** 去首尾空格，空串转 null；和 EmpServiceImpl 里的同名方法保持一致的行为 */
    private String blankToNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
