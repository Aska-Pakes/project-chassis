package com.xx.server.config;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.TimeZone;

/**
 * Jackson JSON 序列化配置
 * <p>
 * 统一配置：
 * - 日期格式: yyyy-MM-dd HH:mm:ss
 * - 时区: Asia/Shanghai (GMT+8)
 * - Long → String (防止 JS 精度丢失)
 * - null 值不序列化
 * - 日期不写成时间戳
 * - LocalDateTime 序列化/反序列化
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Configuration
public class JacksonConfig {

    /** 统一日期格式 */
    private static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";
    /** 统一时区 */
    private static final String TIME_ZONE = "Asia/Shanghai";

    /**
     * 自定义 Jackson ObjectMapper
     * <p>
     * Jackson2ObjectMapperBuilderCustomizer 是 Spring Boot 推荐的配置方式，
     * 不会完全替换默认的 ObjectMapper，只是在其基础上做定制。
     */
    @Bean
    public Jackson2ObjectMapperBuilderCustomizer jacksonCustomizer() {
        return builder -> {
            // 日期格式
            builder.simpleDateFormat(DATE_TIME_PATTERN);
            // 时区
            builder.timeZone(TimeZone.getTimeZone(TIME_ZONE));
            // null 值不序列化 (减少响应体积)
            builder.serializationInclusion(JsonInclude.Include.NON_NULL);
            // 日期不写成时间戳数字
            builder.featuresToDisable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

            // ---- Long → String 序列化 (防止 JS Number 精度丢失) ----
            // JavaScript 只能安全表示 ±2^53 的整数，超过此范围的 Long 值会丢失精度
            // 例如 Snowflake 算法生成的 19 位 ID 在 JS 中会变成错误的值
            builder.serializerByType(Long.class, ToStringSerializer.instance);
            builder.serializerByType(Long.TYPE, ToStringSerializer.instance);

            // ---- LocalDateTime 序列化/反序列化 ----
            JavaTimeModule javaTimeModule = new JavaTimeModule();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DATE_TIME_PATTERN);
            javaTimeModule.addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(formatter));
            javaTimeModule.addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(formatter));
            builder.modules(javaTimeModule);
        };
    }
}
