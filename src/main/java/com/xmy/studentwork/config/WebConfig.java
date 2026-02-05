package com.xmy.studentwork.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 映射 /files/** -> 本地 upload 目录
        // file:D:/code/.../upload/
        String uploadDir = "file:" + System.getProperty("user.dir") + "/upload/";
        registry.addResourceHandler("/files/**")
                .addResourceLocations(uploadDir);
    }
}
