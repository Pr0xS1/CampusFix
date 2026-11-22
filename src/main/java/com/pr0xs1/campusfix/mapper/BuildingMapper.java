package com.pr0xs1.campusfix.mapper;

import com.pr0xs1.campusfix.pojo.Building;
import com.pr0xs1.campusfix.pojo.BuildingQueryParam;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface BuildingMapper {
    /**
     * 分页查询（分页交给 PageHelper，SQL 里不写 LIMIT）
     * SQL 写在 resources/mapper/BuildingMapper.xml，条件用 if 标签动态拼接
     *
     * @param param 查询参数：keyword / campus
     * @return 查询结果
     */
    List<Building> list(BuildingQueryParam param);

    @Select("SELECT * FROM building WHERE id = #{id}")
    Building getById(@Param("id") Integer id);

    @Select("SELECT COUNT(*) FROM repair_order WHERE building_id = #{id} AND is_deleted = 0")
    Long countOrdersByBuildingId(@Param("id") Integer id);

    @Delete("DELETE FROM building WHERE id = #{id}")
    void deleteById(@Param("id") Integer id);

    @Select("SELECT COUNT(*) FROM building WHERE name = #{name} " +
            "  AND (#{excludeId} IS NULL OR id != #{excludeId})")
    Long countByName(@Param("name") String name, @Param("excludeId") Integer excludeId);

    @Insert("INSERT INTO building (name, code, campus, floors, status) " +
            "VALUES (#{name}, #{code}, #{campus}, #{floors}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Building building);

    @Select("SELECT id, name, campus FROM building " +
            "WHERE status = 1 " +
            "ORDER BY campus ASC, name ASC")
    List<Building> listOptions();

    /**
     * 按 id 更新楼宇；create_time / update_time 交给数据库处理
     * @return 影响行数
     */
    @Update("UPDATE building SET name = #{name}, code = #{code}, campus = #{campus}, " +
            "floors = #{floors}, status = #{status} " +
            "WHERE id = #{id}")
    int update(Building building);

}
