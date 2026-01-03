package com.financial.viewer.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Value("${cors.allowed-origins:http://localhost:3000,http://localhost:5173,http://localhost:8081}")
    private String allowedOrigins;
    
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        String[] origins = allowedOrigins.split(",");
        String[] originPatterns = new String[origins.length + 2];
        
        // 환경 변수에서 받은 origins 복사
        System.arraycopy(origins, 0, originPatterns, 0, origins.length);
        
        // 로컬 개발을 위한 기본 패턴 추가
        originPatterns[origins.length] = "http://localhost:*";
        originPatterns[origins.length + 1] = "http://127.0.0.1:*";
        
        registry.addMapping("/api/**")
                .allowedOriginPatterns(originPatterns)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}

