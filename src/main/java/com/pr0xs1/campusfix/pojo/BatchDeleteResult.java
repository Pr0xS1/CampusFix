package com.pr0xs1.campusfix.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 批量删除结果
 * <p>
 * 批量删不搞"一条失败全部回滚"：勾了 3 个人，其中 1 个还有在办工单，
 * 正确做法是把另外 2 个删掉、并明确告诉用户哪 1 个没删成。
 * 全部回滚的话用户得自己一个个试，体验更差。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BatchDeleteResult {
    /** 成功条数 */
    private Integer success;
    /** 失败条数 */
    private Integer failed;
    /** 失败的 id，前端据此提示具体是哪几条 */
    private List<Integer> failedIds;
}
