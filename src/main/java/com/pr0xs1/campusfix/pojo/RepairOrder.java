package com.pr0xs1.campusfix.pojo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 报修单实体，对应 repair_order
 * <p>
 * 提交报修和修改报修单都收这个对象。
 * order_no / status / handler_id 这些由后端控制，前端传了也不会采信。
 */
@Data
public class RepairOrder {
    /** 主键，BIGINT */
    private Long id;
    /** 单号：BN + yyyyMMdd + 4 位当日流水，服务端生成 */
    private String orderNo;
    /** 报修人姓名 */
    private String reporterName;
    private String reporterPhone;
    /** 1 学生　2 教职工　3 其他 */
    private Integer reporterType;
    private Integer buildingId;
    /** 具体位置，如"3楼东侧男卫生间" */
    private String location;
    /** 1 水电　2 门窗　3 多媒体　4 网络　5 空调　6 其他 */
    private Integer category;
    /** 1 普通　2 紧急 */
    private Integer urgency;
    private String description;
    /** 图片相对路径，逗号分隔 */
    private String images;
    /** 0 待派单 1 已派单 2 维修中 3 已完成 4 已取消 5 已评价 */
    private Integer status;
    private Integer handlerId;
    private LocalDateTime assignTime;
    private LocalDateTime finishTime;
    private String finishImages;
    /** 1~5 */
    private Integer score;
    private String remark;
    /** 提交人（登录用户）id */
    private Integer creatorId;
    /** 0 未删　1 已逻辑删除 */
    private Integer isDeleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
