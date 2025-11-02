package com.test.bigevent.config;

import jakarta.servlet.MultipartConfigElement;
import org.springframework.boot.web.servlet.MultipartConfigFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.unit.DataSize;
import org.springframework.web.multipart.MultipartResolver;
import org.springframework.web.multipart.support.StandardServletMultipartResolver;

/**
 * 文件上传配置类
 */
@Configuration
public class FileUploadConfig {

    /**
     * 配置MultipartResolver
     */
    @Bean
    public MultipartResolver multipartResolver() {
        return new StandardServletMultipartResolver();
    }

    /**
     * 配置文件上传参数
     */
    @Bean
    public MultipartConfigElement multipartConfigElement() {
        MultipartConfigFactory factory = new MultipartConfigFactory();

        // 设置单个文件最大大小 (5MB)
        factory.setMaxFileSize(DataSize.ofMegabytes(5));

        // 设置总请求最大大小 (20MB)
        factory.setMaxRequestSize(DataSize.ofMegabytes(20));

        // 设置文件写入磁盘的阈值 (2MB)
        factory.setFileSizeThreshold(DataSize.ofMegabytes(2));

        return factory.createMultipartConfig();
    }
}
