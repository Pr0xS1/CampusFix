package com.pr0xs1.campusfix.pojo;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 报修单分页查询参数，对应 GET /orders
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OrderQueryParam extends PageQueryParam {
    /** 单号，模糊 */
    private String orderNo;
    private Integer buildingId;
    /** 1 水电　2 门窗　3 多媒体　4 网络　5 空调　6 其他 */
    private Integer category;
    /** 0 待派单 1 已派单 2 维修中 3 已完成 4 已取消 5 已评价 */
    private Integer status;
    private Integer urgency;
    /** 仅管理员传了才生效；维修工会被强制改成自己 */
    private Integer handlerId;
    /** 报修人电话 */
    private String reporterPhone;
    /** 提交时间起，yyyy-MM-dd 或 yyyy-MM-dd HH:mm:ss */
    private String beginTime;
    /** 提交时间止，只传日期时由 Service 补成当天 23:59:59 */
    private String endTime;
    /** 1 只看与我相关 */
    private Integer onlyMine;

    /**
     * 下面两个字段由 Service 按登录身份填充，不接受前端传值：
     * 报修人只能看自己提交的，维修工只能看派给自己的
     */
    private Integer creatorId;
    /** onlyMine=1 且是管理员时，用它同时匹配"我提交的"和"派给我的" */
    private Integer mineEmpId;
}
