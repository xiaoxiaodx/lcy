package com.lcy.ky;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@SpringBootApplication
@EnableScheduling
@EnableWebMvc
@MapperScan(value = "com.lcy.ky.mapper")
public class KyApplication {

    public static void main(String[] args) {
        SpringApplication.run(KyApplication.class, args);
    }

}
