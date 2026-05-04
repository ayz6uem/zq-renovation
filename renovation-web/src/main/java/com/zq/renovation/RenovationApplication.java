package com.zq.renovation;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
@MapperScan("com.zq.renovation.dao.mapper")
public class RenovationApplication {

    public static void main(String[] args) {
        SpringApplication.run(RenovationApplication.class, args);
    }
}
