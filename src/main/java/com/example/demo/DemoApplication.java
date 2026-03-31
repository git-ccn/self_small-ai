package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Spring Boot 主启动类
 * 
 * @author demo
 * @since 1.0.0
 */
@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
        System.out.println("=================================");
        System.out.println("Spring Boot 应用启动成功！");
        System.out.println("访问地址: http://localhost:8081");
        System.out.println("=================================");
    }
}
