package com.xmy.studentwork;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@MapperScan("com.xmy.studentwork.mapper")
@SpringBootApplication
@EnableScheduling
public class StudentworkApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentworkApplication.class, args);
    }

}
