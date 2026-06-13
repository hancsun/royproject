package com.commerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * 스프링 커머스 메인 애플리케이션
 * SpringBootServletInitializer 상속 → 외부 Tomcat WAR 배포 지원
 */
@SpringBootApplication
public class CommerceApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(CommerceApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(CommerceApplication.class, args);
    }
}
