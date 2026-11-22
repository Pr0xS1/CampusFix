package com.pr0xs1.campusfix.pojo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import static com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(NON_NULL)
public class UploadResult {
    /** 访问路径，如 /upload/order/2026/11/22/9f2c1a3b.jpg */
    private String url;

    /** 原始文件名，仅供前端展示 */
    private String name;

    /** 文件大小，字节 */
    private Long size;

}
