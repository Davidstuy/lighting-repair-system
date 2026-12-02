package com.wenda.lighting;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@MapperScan("com.wenda.lighting.mapper")
public class LightingApplication {

    public static void main(String[] args) {
        SpringApplication.run(LightingApplication.class, args);
    }
}
