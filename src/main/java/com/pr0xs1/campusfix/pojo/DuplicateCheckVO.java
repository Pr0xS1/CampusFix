package com.pr0xs1.campusfix.pojo;

import lombok.Data;

/**
 * 重复报修检测结果（GET /orders/check-duplicate）
 * <p>
 * 只用于提示，不阻断提交：同一位置 24 小时内可能真的又坏了一次。
 */
@Data
public class DuplicateCheckVO {
    /** 是否命中重复 */
    private Boolean duplicated;
    /** 命中的报修单 id，没命中时为 null */
    private String orderId;
    private String orderNo;
    /** 命中的单当前处于什么状态，前端提示语里要带上 */
    private String statusName;
}
