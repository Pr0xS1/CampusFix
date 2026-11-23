package com.pr0xs1.campusfix.service;

import com.pr0xs1.campusfix.pojo.EmpQueryParam;
import com.pr0xs1.campusfix.pojo.PageResult;

public interface EmpService {

    /** 分页查询维修工列表 */
    PageResult pageQuery(EmpQueryParam param);
}
