package com.pr0xs1.campusfix.handler;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 逗号串 ↔ List&lt;String&gt;
 * <p>
 * 库里的 images / finish_images 存的是 "/upload/a.jpg,/upload/b.jpg" 这种逗号串，
 * 但前端要的是数组。用 TypeHandler 在映射层做完，VO 里就能直接声明成 List。
 * <p>
 * 故意不注册成全局（不做 type-handlers-package 扫描），只在 OrderMapper.xml 的 resultMap 里
 * 显式指定——否则所有 List 参数都会被它接管，容易误伤。
 */
public class StringListTypeHandler extends BaseTypeHandler<List<String>> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<String> parameter, JdbcType jdbcType)
            throws SQLException {
        ps.setString(i, String.join(",", parameter));
    }

    @Override
    public List<String> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return split(rs.getString(columnName));
    }

    @Override
    public List<String> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return split(rs.getString(columnIndex));
    }

    @Override
    public List<String> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return split(cs.getString(columnIndex));
    }

    /** null 和空串都返回空数组，前端直接 v-for 不用判空 */
    private List<String> split(String raw) {
        if (raw == null || raw.isBlank()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(Arrays.asList(raw.split(",")));
    }
}
