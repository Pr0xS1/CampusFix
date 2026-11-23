package com.pr0xs1.campusfix.pojo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 流转记录（repair_flow），时间轴的一行
 */
@Data
public class FlowVO {
    private String id;
    /**
     * 所属报修单 id。
     * 只在写入时用（insert 需要它），返回给前端时没有意义——时间轴本来就在某张单的详情里，
     * 所以用 @JsonIgnore 藏掉，保持和接口文档一致
     */
    @JsonIgnore
    private Long orderId;
    /** SUBMIT / ASSIGN / ACCEPT / START / FINISH / CANCEL / APPRAISE */
    private String action;
    /** 变更前状态，首次提交为 null */
    private Integer fromStatus;
    private Integer toStatus;
    private Integer operatorId;
    private String operatorName;
    /** 处理说明 / 取消原因 */
    private String content;
    private LocalDateTime createTime;
}
