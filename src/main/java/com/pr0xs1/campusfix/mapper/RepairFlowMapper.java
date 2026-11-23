package com.pr0xs1.campusfix.mapper;

import com.pr0xs1.campusfix.pojo.FlowVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * repair_flow 流转记录
 * <p>
 * 写入时直接复用 FlowVO 当参数（字段完全够用），不单开一个实体类。
 */
@Mapper
public interface RepairFlowMapper {

    /** 追加一条流转记录，每次状态变更写一条 */
    int insert(FlowVO flow);

    /**
     * 某单的全部流转记录，按时间升序——时间轴要从上往下讲流程
     * 同一秒内可能写多条，再按 id 兜底，避免顺序抖动
     */
    @Select("SELECT id, action, from_status, to_status, operator_id, operator_name, content, create_time " +
            "FROM repair_flow WHERE order_id = #{orderId} " +
            "ORDER BY create_time ASC, id ASC")
    List<FlowVO> listByOrderId(@Param("orderId") Long orderId);
}
