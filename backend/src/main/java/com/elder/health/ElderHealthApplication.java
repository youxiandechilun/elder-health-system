package com.elder.health;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.elder.health.mapper")
public class ElderHealthApplication {
    public static void main(String[] args) {
        SpringApplication.run(ElderHealthApplication.class, args);
    }
}
