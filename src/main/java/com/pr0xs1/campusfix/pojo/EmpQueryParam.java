package com.pr0xs1.campusfix.pojo;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 维修工分页查询参数，对应 GET /emps 的 query 参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class EmpQueryParam extends PageQueryParam {
    /** 姓名，模糊匹配 */
    private String name;

    /** 所属班组 */
    private Integer deptId;

    /** 工种：1 电工 2 水暖 3 木工 4 多媒体 5 网络 6 空调 */
    private Integer job;

    /** 状态：1 在职 0 停用 */
    private Integer status;

    /**
     * 角色：1 管理员 2 维修工 3 报修人
     * 不传时由 Service 补成 2，因此列表默认只出维修工
     */
    private Integer role;
}
