package com.xx.server.framework.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.io.IOException;

/**
 * 请求体重复读取过滤器
 * <p>
 * 问题: HttpServletRequest 的 InputStream 默认只能读取一次。
 * 当 LogInterceptor 先读取了 Body 用于日志记录后，Spring MVC 的
 * HttpMessageConverter 就无法再读取 Body 进行 @RequestBody 反序列化。
 * <p>
 * 解决: 使用 Spring 内置的 ContentCachingRequestWrapper 包装请求，
 * 它会缓存请求体内容，允许后续代码多次读取。
 * <p>
 * 注意: 此过滤器需要最高优先级 (Ordered.HIGHEST_PRECEDENCE)，
 * 确保在其他任何组件读取 Body 之前完成包装。
 *
 * @author Pakes
 * @date 2026/07/14
 */
@Slf4j
@Component
@Order(Integer.MIN_VALUE)  // 最高优先级: 确保第一个执行
public class RepeatableReadFilter implements Filter {

    /** 排除文件上传请求 (multipart 请求的 Body 已由 MultipartResolver 处理) */
    private static final String MULTIPART_CONTENT_TYPE = "multipart/form-data";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String contentType = httpRequest.getContentType();

        // 文件上传请求不需要包装 (MultipartResolver 已处理)
        if (contentType != null && contentType.contains(MULTIPART_CONTENT_TYPE)) {
            chain.doFilter(request, response);
            return;
        }

        // 包装请求以支持 Body 多次读取
        // ContentCachingRequestWrapper 在第一次读取时缓存内容，后续 getContentAsByteArray() 可重复获取
        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper(httpRequest);

        try {
            chain.doFilter(wrappedRequest, response);
        } finally {
            // 可选: 在 finally 块中记录 Body 内容用于调试
            // byte[] body = wrappedRequest.getContentAsByteArray();
            // if (body.length > 0) log.debug("请求体: {}", new String(body, StandardCharsets.UTF_8));
        }
    }
}
