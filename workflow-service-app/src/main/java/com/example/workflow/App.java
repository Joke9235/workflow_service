package com.example.workflow;

import com.example.workflow.constant.SysInfo;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@MapperScan(basePackages = "com.example.workflow.dal.dao")
@EnableFeignClients(basePackages = "com.example.workflow.client")
@EnableScheduling
public class App {

    public static void main(String[] args) {
        System.setProperty(SysInfo.MODULE_ID_KEY, "1613556");
        SpringApplication.run(App.class, args);
    }
}
