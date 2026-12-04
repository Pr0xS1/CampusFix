package com.pr0xs1.campusfix.config;

import com.pr0xs1.campusfix.interceptor.AuthInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 静态资源映射与拦截器注册
 * <p>
 * FileController 上传成功后返回 /upload/xxx/2026/11/22/yyy.png，
 * 这个路径需要能直接访问到磁盘文件，否则前端 img 标签全是 404。
 * <p>
 * 上线时通常改由 Nginx 直接托管 upload 目录，那时可以删掉静态映射这段。
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * 必须和 FileController 里的 campusfix.upload.path 用同一个配置项，
     * 否则文件写到 A 目录、URL 却从 B 目录读。
     */
    @Value("${campusfix.upload.path:./upload}")
    private String uploadPath;

    /** 注入容器里的那个 Bean，不要 new：它需要 JwtUtil 的密钥配置 */
    @Autowired
    private AuthInterceptor authInterceptor;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 统一转成绝对路径：相对路径的 file: 是相对 JVM 工作目录的，
        // IDE 直接跑和打成 jar 跑，工作目录不同，容易读不到文件
        Path dir = Paths.get(uploadPath).toAbsolutePath().normalize();
        String location = dir.toUri().toString();
        // 目录不存在时 toUri() 不会补结尾斜杠，不补的话 Spring 会把它当文件解析
        if (!location.endsWith("/")) {
            location = location + "/";
        }

        registry.addResourceHandler("/upload/**")
                .addResourceLocations(location);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 默认全部接口都要登录，只有下面三个例外。
        // 白名单写"排除"而不是"只拦业务接口"：以后新增接口忘了登记，
        // 结果是被保护住（多一次 401），而不是裸奔
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        // 登录接口本身没有 token 可带，必须放行
                        "/auth/login",
                        // 图片是给 <img> 直接加载的，浏览器不会带 Authorization 头
                        "/upload/**",
                        // Boot 的默认错误转发路径，拦下来会让 404/500 的响应体被覆盖成"未登录"
                        "/error"
                );
    }
}
