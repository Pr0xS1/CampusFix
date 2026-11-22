package com.pr0xs1.campusfix.pojo;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 楼宇分页查询参数，对应 GET /buildings 的 query 参数
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BuildingQueryParam extends PageQueryParam {
    /** 关键字：匹配楼宇名称或编号 */
    private String keyword;

    /** 所属校区 */
    private String campus;
}
