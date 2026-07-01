package com.restaurant;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(exclude = {
    org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration.class,
    org.springframework.boot.autoconfigure.session.SessionAutoConfiguration.class
})
@MapperScan("com.restaurant.mapper")
@EnableScheduling
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
        System.out.println("========================================");
        System.out.println("  在线餐饮店铺平台服务已启动！");
        System.out.println("  服务端口: 8080");
        System.out.println("  API 文档: http://localhost:8080/api/doc.html");
        System.out.println("  Druid 监控: http://localhost:8080/api/druid/");
        System.out.println("========================================");
    }
}