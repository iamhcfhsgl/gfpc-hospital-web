package com.example.demo.web;

import com.example.demo.admin.config.AdminPermissionInterceptor;

import jakarta.annotation.Resource;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * <p>
 * Web 配置：注册后台内容管理写接口的权限拦截器，并把上传目录映射成 /uploads/**
 * </p>
 *
 * @author anxy
 * @since 2026-12-17
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Resource
    private AdminPermissionInterceptor adminPermissionInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminPermissionInterceptor)
                .addPathPatterns("/classList/**", "/department/**", "/health/**",
                        "/notice/**", "/message/**", "/reply/**", "/site/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(UploadStore.URL_PREFIX + "**")
                .addResourceLocations(UploadStore.dir().toUri().toString());
    }
}
