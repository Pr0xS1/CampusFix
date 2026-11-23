package com.pr0xs1.campusfix.pojo;

import lombok.Data;

import java.time.LocalDate;

/**
 * 维修工详情视图对象（GET /emps/{id}）
 * <p>
 * 和列表用的 EmpVO 的区别：这里没有 workingCount / monthCount / avgScore。
 * 详情接口是给编辑弹窗回填表单的，弹窗里不显示统计数字，多查三个子查询纯属浪费。
 * <p>
 * 不直接复用 EmpVO 加 @JsonInclude(NON_NULL)：项目约定"空值返回 null、不省略字段"，
 * 省略字段会让前端拿到的结构和列表页不一致。
 */
@Data
public class EmpDetailVO {
    private Integer id;
    private String username;
    private String name;
    /** 1 男　2 女 */
    private Integer gender;
    private String image;
    /** 工种：1 电工 2 水暖 3 木工 4 多媒体 5 网络 6 空调 */
    private Integer job;
    private String jobName;
    /** 库列名是 entrydate（无下划线），故意同名以便自动映射 */
    private LocalDate entrydate;
    private Integer deptId;
    private String deptName;
    private String phone;
    /** 1 管理员　2 维修工　3 报修人 */
    private Integer role;
    /** 1 在职　0 停用 */
    private Integer status;
}
