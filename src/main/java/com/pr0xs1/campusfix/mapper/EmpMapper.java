package com.pr0xs1.campusfix.mapper;

import com.pr0xs1.campusfix.pojo.Emp;
import com.pr0xs1.campusfix.pojo.EmpDetailVO;
import com.pr0xs1.campusfix.pojo.EmpInfoVO;
import com.pr0xs1.campusfix.pojo.EmpOptionVO;
import com.pr0xs1.campusfix.pojo.EmpQueryParam;
import com.pr0xs1.campusfix.pojo.EmpVO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface EmpMapper {

    /**
     * 维修工分页查询
     * 分页交给 PageHelper，SQL 里不写 LIMIT
     */
    List<EmpVO> list(EmpQueryParam param);

    /**
     * 详情：联 dept 取班组名、CASE 转工种名，不查三个统计字段
     * SQL 在 EmpMapper.xml
     */
    EmpDetailVO getDetailById(@Param("id") Integer id);

    /**
     * 按 id 查完整实体（含密码），用于存在性校验与密码比对
     * <p>
     * entrydate 列显式起别名 entryDate，否则列名和属性名对不上，日期会静默为 null
     */
    @Select("SELECT id, username, password, name, gender, image, job, " +
            "       entrydate AS entryDate, dept_id, phone, role, status, " +
            "       create_time, update_time " +
            "FROM emp WHERE id = #{id}")
    Emp getById(@Param("id") Integer id);

    /**
     * 登录用：按用户名查完整实体（含密码）
     * <p>
     * 单独写一个而不是改 countByUsername：那个只返回计数，拿不到密码也就没法比对。
     * username 上有唯一索引，最多一行。
     */
    @Select("SELECT id, username, password, name, gender, image, job, " +
            "       entrydate AS entryDate, dept_id, phone, role, status, " +
            "       create_time, update_time " +
            "FROM emp WHERE username = #{username}")
    Emp getByUsername(@Param("username") String username);

    /**
     * 登录返回体 / 当前用户：联 dept 取班组名，不查密码
     * <p>
     * 直接映射成 EmpInfoVO，前端拿到就能渲染顶栏和菜单。
     * dept_id 靠下划线转驼峰映射成 deptId，班组为空时 LEFT JOIN 给 null
     */
    @Select("SELECT e.id, e.username, e.name, e.image, e.role, e.dept_id, d.name AS dept_name " +
            "FROM emp e LEFT JOIN dept d ON d.id = e.dept_id " +
            "WHERE e.id = #{id}")
    EmpInfoVO getInfoById(@Param("id") Integer id);

    /**
     * 用户名是否已存在
     * @param excludeId 修改时传自身 id，新增传 null
     */
    @Select("SELECT COUNT(*) FROM emp WHERE username = #{username} " +
            "  AND (#{excludeId} IS NULL OR id != #{excludeId})")
    Long countByUsername(@Param("username") String username, @Param("excludeId") Integer excludeId);

    /**
     * 新增维修工
     * 列名是 entrydate（无下划线），属性是 entryDate，这里对应的是 #{entryDate}
     */
    @Insert("INSERT INTO emp (username, password, name, gender, image, job, entrydate, dept_id, phone, role, status) " +
            "VALUES (#{username}, #{password}, #{name}, #{gender}, #{image}, #{job}, #{entryDate}, #{deptId}, #{phone}, #{role}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Emp emp);

    /**
     * 按 id 更新；password 为空时不更新（不是置空）
     * SQL 在 EmpMapper.xml
     */
    int update(Emp emp);

    @Delete("DELETE FROM emp WHERE id = #{id}")
    int deleteById(@Param("id") Integer id);

    /**
     * 该维修工手上未完结的工单数（待派单 0、已派单 1、维修中 2）
     * 大于 0 就不允许删除，否则这些单会变成没人处理的孤儿
     */
    @Select("SELECT COUNT(*) FROM repair_order " +
            "WHERE handler_id = #{empId} AND is_deleted = 0 AND status IN (0, 1, 2)")
    Long countUnfinishedOrders(@Param("empId") Integer empId);

    @Update("UPDATE emp SET password = #{password} WHERE id = #{id}")
    int updatePassword(@Param("id") Integer id, @Param("password") String password);

    /**
     * 派单候选：只查在职维修工
     * @param jobs 工种匹配范围；为空表示不限，此时 recommended 全为 false
     */
    List<EmpOptionVO> listOptions(@Param("jobs") List<Integer> jobs);
}
