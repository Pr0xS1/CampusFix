package com.pr0xs1.campusfix.config;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.ext.javatime.deser.LocalDateTimeDeserializer;
import tools.jackson.databind.ext.javatime.ser.LocalDateTimeSerializer;
import tools.jackson.databind.module.SimpleModule;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Jackson 全局配置
 * <p>
 * 统一把 LocalDateTime 输出成 yyyy-MM-dd HH:mm:ss。
 * 默认是 yyyy-MM-ddTHH:mm:ss（带 T），前端直接显示会带个 T，也不符合接口文档。
 * LocalDate 不用配，默认就是 yyyy-MM-dd。
 * <p>
 * 注意本项目是 Spring Boot 4 + Jackson 3，包名是 tools.jackson.*，
 * 网上大量教程写的 com.fasterxml.jackson.* 在这里编译不过。
 * <p>
 * 关于 Long 主键转字符串：接口文档建议全局配置 serializerByType(Long, ToStringSerializer)，
 * 但那样会把 PageResult.total 也变成字符串（"6"），分页组件拿到字符串会出问题。
 * 所以这里不做全局转换，改为在订单相关的 VO 里把 id 字段直接声明成 String，
 * 精确到"主键"而不是"所有 Long"。
 */
@Configuration
public class JacksonConfig {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Bean
    public JsonMapperBuilderCustomizer campusFixJsonCustomizer() {
        return builder -> {
            SimpleModule module = new SimpleModule("campusfix");
            module.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(DATE_TIME));
            module.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(DATE_TIME));
            builder.addModule(module);
        };
    }
}
