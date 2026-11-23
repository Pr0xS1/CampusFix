package com.pr0xs1.campusfix.mapper;

import com.pr0xs1.campusfix.pojo.EmpQueryParam;
import com.pr0xs1.campusfix.pojo.EmpVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface EmpMapper {

    /**
     * 维修工分页查询
     * 分页交给 PageHelper，SQL 里不写 LIMIT
     */
    List<EmpVO> list(EmpQueryParam param);
}
