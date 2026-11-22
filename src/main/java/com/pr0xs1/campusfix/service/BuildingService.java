package com.pr0xs1.campusfix.service;

import com.pr0xs1.campusfix.pojo.Building;
import com.pr0xs1.campusfix.pojo.BuildingQueryParam;
import com.pr0xs1.campusfix.pojo.PageResult;

import java.util.List;

public interface BuildingService {
    /** 分页查询建筑信息
     * @param param 查询参数：页码、每页条数、关键字、校区
     * @return PageResult 分页结果
     */
    PageResult pageQuery(BuildingQueryParam param);

    void deleteById(Integer id);

    void add(Building building);

    List<Building> listOptions();

    Building getById(Integer id);

    void update(Building building);
}
