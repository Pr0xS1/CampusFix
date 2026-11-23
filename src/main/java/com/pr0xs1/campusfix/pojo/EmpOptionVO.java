package com.pr0xs1.campusfix.pojo;

import lombok.Data;

/**
 * 派单候选项（GET /emps/options）
 */
@Data
public class EmpOptionVO {
    private Integer id;
    private String name;
    private String jobName;
    private String deptName;
    /** 在办工单数：已派单 + 维修中 */
    private Integer workingCount;
    /**
     * 是否工种匹配。
     * 由 SQL 比较得出，不是表字段——前端拿它给候选人打"推荐"标签并排到前面
     */
    private Boolean recommended;
}
