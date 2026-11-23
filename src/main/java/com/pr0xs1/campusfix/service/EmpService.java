package com.pr0xs1.campusfix.service;

import com.pr0xs1.campusfix.pojo.BatchDeleteResult;
import com.pr0xs1.campusfix.pojo.Emp;
import com.pr0xs1.campusfix.pojo.EmpDetailVO;
import com.pr0xs1.campusfix.pojo.EmpOptionVO;
import com.pr0xs1.campusfix.pojo.EmpQueryParam;
import com.pr0xs1.campusfix.pojo.PageResult;
import com.pr0xs1.campusfix.pojo.PasswordParam;

import java.util.List;

public interface EmpService {

    /** 分页查询维修工列表 */
    PageResult pageQuery(EmpQueryParam param);

    /** 详情：编辑弹窗回填，不含密码与统计字段 */
    EmpDetailVO getById(Integer id);

    /** 新增维修工 */
    void add(Emp emp);

    /** 修改维修工，password 为空表示不修改密码 */
    void update(Emp emp);

    /** 删除单个维修工 */
    void deleteById(Integer id);

    /** 批量删除，返回部分成功的结果 */
    BatchDeleteResult deleteBatch(List<Integer> ids);

    /** 修改密码：本人校验原密码，管理员可直接重置 */
    void updatePassword(Integer id, PasswordParam param);

    /**
     * 派单候选：只出在职维修工，工种匹配的排前面
     * @param job      工种，优先于 category
     * @param category 报修类型，用于反推工种
     */
    List<EmpOptionVO> listOptions(Integer job, Integer category);
}
