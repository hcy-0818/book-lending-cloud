package com.booklend.discuss;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = {"com.booklend"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.booklend")
@MapperScan("com.booklend.discuss.mapper")
public class DiscussApplication {
    public static void main(String[] args) {
        SpringApplication.run(DiscussApplication.class, args);
    }
}
