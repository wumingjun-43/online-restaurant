package com.restaurant.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 文件上传配置类
 * 将本地磁盘上的文件目录映射为 HTTP 可访问的 URL 路径
 * 这样前端可以通过 URL 直接访问上传的图片等资源
 */
@Configuration
public class FileUploadConfig implements WebMvcConfigurer {

    /** 从配置文件中读取文件上传目录路径 */
    @Value("${file.upload.path}")
    private String uploadPath;

    /** 从配置文件中读取文件访问 URL 前缀 */
    @Value("${file.upload.access-url}")
    private String accessUrl;

    /**
     * 配置静态资源映射规则
     * 将 /api/upload/** 的请求映射到本地磁盘的 uploadPath 目录
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 确保上传目录存在，不存在则创建
        java.io.File uploadDir = new java.io.File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        // 添加资源处理器：当请求 /api/upload/** 时，从本地磁盘目录读取文件
        registry.addResourceHandler("/api/upload/**")
                .addResourceLocations("file:" + uploadPath + "/")
                .setCachePeriod(86400); // 缓存一天
    }
}
