package com.pr0xs1.campusfix.service;

import com.pr0xs1.campusfix.pojo.DuplicateCheckVO;
import com.pr0xs1.campusfix.pojo.FlowVO;
import com.pr0xs1.campusfix.pojo.OrderDetailVO;
import com.pr0xs1.campusfix.pojo.OrderFormParam;
import com.pr0xs1.campusfix.pojo.OrderQueryParam;
import com.pr0xs1.campusfix.pojo.PageResult;

import java.util.List;

public interface OrderService {

    /** 分页列表，按登录角色自动过滤数据范围 */
    PageResult pageQuery(OrderQueryParam param);

    /** 详情：主表 + 流转记录，按角色校验归属 */
    OrderDetailVO getById(Long id);

    /** 提交报修，返回新单 id */
    Long submit(OrderFormParam param);

    /** 重复报修检测：只提示，不阻断 */
    DuplicateCheckVO checkDuplicate(Integer buildingId, String location, Integer category);

    /** 修改报修单：只有待派单能改，本人或管理员 */
    void update(Long id, OrderFormParam param);

    /** 逻辑删除，仅管理员 */
    void deleteById(Long id);

    /** 流转记录，用于只刷新时间轴的场景 */
    List<FlowVO> listFlows(Long id);
}
