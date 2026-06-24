package com.asmr.config;

import com.asmr.interceptor.JwtInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置
 * 注册 JWT 拦截器, 配置拦截路径和排除路径
 *
 * @author asmr-team
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private JwtInterceptor jwtInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                // 拦截所有路径
                .addPathPatterns("/api/**")
                // 排除认证相关路径
                .excludePathPatterns(
                        "/api/v1/auth/**",
                        // Swagger/Knife4j 相关路径
                        "/swagger**/**",
                        "/doc.html",
                        "/webjars/**",
                        "/v2/api-docs",
                        "/v2/api-docs/**",
                        "/v3/api-docs",
                        "/v3/api-docs/**",
                        // 健康检查
                        "/api/health"
                );
    }
}
