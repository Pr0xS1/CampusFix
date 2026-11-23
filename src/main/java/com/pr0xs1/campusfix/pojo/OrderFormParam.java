package com.pr0xs1.campusfix.pojo;

import lombok.Data;

import java.util.List;

/**
 * 提交 / 修改报修单的表单参数
 * <p>
 * 没有直接用 RepairOrder 接 @RequestBody：库里 images 是逗号串，
 * 而前端按接口文档传的是数组 ["/upload/a.jpg"]，直接用实体会反序列化失败。
 * 这里收数组，Service 里再拼成逗号串。
 * <p>
 * 修改报修单只有 location / category / urgency / description / images 这 5 个字段会生效，
 * 其余字段即使传了也被忽略（见 OrderMapper.xml 的 update）。
 */
@Data
public class OrderFormParam {
    private String reporterName;
    private String reporterPhone;
    /** 1 学生　2 教职工　3 其他 */
    private Integer reporterType;
    private Integer buildingId;
    private String location;
    /** 1 水电　2 门窗　3 多媒体　4 网络　5 空调　6 其他 */
    private Integer category;
    /** 1 普通　2 紧急，不传默认 1 */
    private Integer urgency;
    private String description;
    /** 最多 6 张 */
    private List<String> images;
}
