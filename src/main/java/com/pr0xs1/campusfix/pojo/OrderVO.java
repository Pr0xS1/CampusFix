package com.pr0xs1.campusfix.pojo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 报修单列表行（GET /orders）
 * <p>
 * id 用 String：repair_order.id 是 BIGINT，超过 2^53 之后 JS 会丢精度，
 * 直接当字符串传最省事，前端也不用再做转换。
 */
@Data
public class OrderVO {
    private String id;
    private String orderNo;
    private String reporterName;
    private String reporterPhone;
    /** 1 学生　2 教职工　3 其他 */
    private Integer reporterType;
    private Integer buildingId;
    private String buildingName;
    private String location;
    private Integer category;
    /** 中文名由 SQL 的 CASE 直接给出，前端不用再维护字典 */
    private String categoryName;
    /** 1 普通　2 紧急 */
    private Integer urgency;
    private String description;
    private Integer status;
    private String statusName;
    private String handlerId;
    private String handlerName;
    private LocalDateTime createTime;
    /**
     * 已等待分钟数。
     * 只在 status = 0（待派单）时有值，其余状态为 null——
     * 已派单之后该看的是处理时长，不是等待时长
     */
    private Long waitingMinutes;
}
