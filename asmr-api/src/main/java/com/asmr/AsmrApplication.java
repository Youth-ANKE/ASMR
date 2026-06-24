package com.asmr;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ASMR 平台后端 API 主启动类
 *
 * @author asmr-team
 */
@SpringBootApplication
@MapperScan("com.asmr.mapper")
public class AsmrApplication {

    public static void main(String[] args) {
        SpringApplication.run(AsmrApplication.class, args);
    }
}
