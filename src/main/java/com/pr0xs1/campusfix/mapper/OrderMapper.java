package com.pr0xs1.campusfix.mapper;

import com.pr0xs1.campusfix.pojo.DuplicateCheckVO;
import com.pr0xs1.campusfix.pojo.OrderDetailVO;
import com.pr0xs1.campusfix.pojo.OrderQueryParam;
import com.pr0xs1.campusfix.pojo.OrderVO;
import com.pr0xs1.campusfix.pojo.RepairOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OrderMapper {

    /**
     * 分页列表：联 building 取楼宇名、联 emp 取维修工名，
     * status / category 的中文名在 SQL 里用 CASE 转，避免 N+1
     * 分页交给 PageHelper，SQL 里不写 LIMIT
     */
    List<OrderVO> list(OrderQueryParam param);

    /** 详情主表；images / finishImages 由 StringListTypeHandler 转成数组 */
    OrderDetailVO getDetailById(@Param("id") Long id);

    /** 查完整实体，用于状态校验与修改前比对 */
    @Select("SELECT * FROM repair_order WHERE id = #{id} AND is_deleted = 0")
    RepairOrder getById(@Param("id") Long id);

    /**
     * 当日已用的最大单号数，用于生成 4 位流水号
     * <p>
     * 注意不加 is_deleted = 0：逻辑删除的单号仍然占用，
     * 带上这个条件会重复生成同一个单号，直接撞唯一索引
     */
    @Select("SELECT COUNT(*) FROM repair_order WHERE order_no LIKE CONCAT(#{prefix}, '%')")
    Long countByOrderNoPrefix(@Param("prefix") String prefix);

    /** 提交报修：单号、状态、提交人由 Service 算好后传进来 */
    int insert(RepairOrder order);

    /** 修改报修单：只允许改这几列，单号/状态/维修工不在 SQL 里出现就改不了 */
    int update(RepairOrder order);

    /** 逻辑删除：报修记录是审计凭证，不物理删 */
    int logicDelete(@Param("id") Long id);

    /**
     * 重复报修检测：同楼宇 + 同位置 + 同类型，24 小时内且未完结
     * 命中时 duplicated 由 Service 补 true
     */
    DuplicateCheckVO checkDuplicate(@Param("buildingId") Integer buildingId,
                                    @Param("location") String location,
                                    @Param("category") Integer category);
}
