package com.javatalentnetwork.hrleave.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        // Spring Boot 2.7 default: treat /resource and /resource/ as equivalent.
        configurer.setUseTrailingSlashMatch(true);
    }
}