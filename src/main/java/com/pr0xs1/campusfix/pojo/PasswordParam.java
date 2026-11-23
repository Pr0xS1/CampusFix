package com.pr0xs1.campusfix.pojo;

import lombok.Data;

/**
 * 修改密码参数（PUT /emps/{id}/password）
 */
@Data
public class PasswordParam {
    private String oldPassword;
    private String newPassword;
}
