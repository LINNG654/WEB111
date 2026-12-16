package com.scenic;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 景区游客量智慧管理系统启动类
 */
@SpringBootApplication
@MapperScan("com.scenic.**.mapper")
public class ScenicFlowApplication {

    public static void main(String[] args) {
        SpringApplication.run(ScenicFlowApplication.class, args);
    }
}
