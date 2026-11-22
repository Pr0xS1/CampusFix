package com.pr0xs1.campusfix.pojo;

import lombok.Data;

/**
 * 分页请求参数基类，各模块的查询参数对象继承它
 */
@Data
public class PageQueryParam {
    /** 当前页码，从 1 开始 */
    private Integer page = 1;

    /** 每页条数 */
    private Integer pageSize = 10;
}
