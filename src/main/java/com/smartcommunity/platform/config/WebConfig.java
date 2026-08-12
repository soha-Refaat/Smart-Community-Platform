package com.smartcommunity.platform.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${app.upload.base-dir}")
    private String baseDir;

    @Value("${app.upload.public-path:/uploads}")
    private String publicPath;

    public void addResourceHandlers(ResourceHandlerRegistry registry){
        String location = "file:" + Paths.get(baseDir).toAbsolutePath().normalize() + "/";
        registry.addResourceHandler(publicPath + "/**")
                .addResourceLocations(location);
    }
}
