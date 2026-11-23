package com.pr0xs1.campusfix.pojo;

import lombok.Data;

import java.time.LocalDate;

/**
 * 维修工列表 / 详情视图对象
 * <p>
 * 不用 Emp 实体直接返回，就是为了保证 password 永远不出去。
 * 少一个字段比多一个 @JsonIgnore 可靠得多——将来给 Emp 加字段也不会漏。
 */
@Data
public class EmpVO {
    private Integer id;
    private String username;
    private String name;
    /** 1 男　2 女 */
    private Integer gender;
    /** 头像相对路径 */
    private String image;
    /** 工种：1 电工 2 水暖 3 木工 4 多媒体 5 网络 6 空调 */
    private Integer job;
    /** 工种名称，SQL 里转换，前端不用再维护一份字典 */
    private String jobName;
    /**
     * 入职日期。
     * 库里的列名就是 entrydate（没有下划线），这里故意保持同名，
     * 驼峰映射能直接对上，JSON 字段也和前端约定一致。
     */
    private LocalDate entrydate;
    private Integer deptId;
    private String deptName;
    private String phone;
    /** 1 管理员　2 维修工　3 报修人 */
    private Integer role;
    /** 1 在职　0 停用 */
    private Integer status;

    /** 在办工单数：已派单 + 维修中，子查询实时算，不落冗余字段 */
    private Integer workingCount;
    /** 本月完成工单数 */
    private Integer monthCount;
    /** 平均评分，从未被评价过时为 null */
    private Double avgScore;
}
