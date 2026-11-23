package com.pr0xs1.campusfix.pojo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 报修单详情（GET /orders/{id}）
 * <p>
 * 比列表多：图片数组、完工图片、评分、评价备注、指派与完工时间、流转记录。
 * images / finishImages 在库里是逗号串，由 StringListTypeHandler 映射成数组。
 */
@Data
public class OrderDetailVO {
    private String id;
    private String orderNo;
    private Integer status;
    private String statusName;

    private String reporterName;
    private String reporterPhone;
    private Integer reporterType;

    private Integer buildingId;
    private String buildingName;
    private String location;
    private Integer category;
    private String categoryName;
    private Integer urgency;
    private String description;
    /** 报修图片，没有图片时是空数组而不是 null */
    private List<String> images;

    private String handlerId;
    private String handlerName;
    private LocalDateTime assignTime;
    private LocalDateTime finishTime;
    /** 完工图片 */
    private List<String> finishImages;

    private Integer score;
    private String remark;
    private LocalDateTime createTime;

    /** 流转记录，按时间升序，用于前端 el-timeline */
    private List<FlowVO> flows;
}
