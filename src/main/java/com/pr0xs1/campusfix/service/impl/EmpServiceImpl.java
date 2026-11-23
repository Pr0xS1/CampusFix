package com.pr0xs1.campusfix.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.pr0xs1.campusfix.mapper.EmpMapper;
import com.pr0xs1.campusfix.pojo.EmpQueryParam;
import com.pr0xs1.campusfix.pojo.EmpVO;
import com.pr0xs1.campusfix.pojo.PageResult;
import com.pr0xs1.campusfix.service.EmpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmpServiceImpl implements EmpService {
    @Autowired
    private EmpMapper empMapper;

    @Override
    public PageResult pageQuery(EmpQueryParam param) {
        // 动态 SQL 用 <if> 判空，不用把 null 转空串；但空格必须去掉，
        // 否则 LIKE '%  李  %' 一条都查不到
        if (param.getName() != null) {
            param.setName(param.getName().trim());
        }

        // 不传角色时默认只查维修工（role = 2），管理员和报修人不混进列表
        if (param.getRole() == null) {
            param.setRole(2);
        }

        Integer page = param.getPage();
        Integer pageSize = param.getPageSize();
        page = (page == null || page < 1) ? 1 : page;
        pageSize = (pageSize == null || pageSize < 1 || pageSize > 100) ? 10 : pageSize;

        // PageHelper 用 ThreadLocal 传分页参数：startPage 之后必须紧跟这一条查询，
        // 中间不能插任何其他 SQL，否则参数会被那条 SQL 吃掉，列表变成全表
        PageHelper.startPage(page, pageSize);
        List<EmpVO> rows = empMapper.list(param);
        PageInfo<EmpVO> info = new PageInfo<>(rows);   // 必须包 mapper 原样的 List，total 才准
        return new PageResult(info.getTotal(), info.getList());
    }
}
