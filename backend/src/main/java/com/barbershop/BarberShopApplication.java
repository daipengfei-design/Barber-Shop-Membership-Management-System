package com.barbershop;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 理发店会员管理系统主应用程序类
 * 应用程序入口点
 */
@SpringBootApplication
@ComponentScan(basePackages = "com.barbershop")
@MapperScan("com.barbershop.dao")
public class BarberShopApplication {

    /**
     * 主方法，应用程序入口
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(BarberShopApplication.class, args);
        System.out.println("\n===========================================");
        System.out.println("理发店会员管理系统后端服务启动成功！");
        System.out.println("访问地址: http://localhost:8080/api");
        System.out.println("API文档地址: http://localhost:8080/api/swagger-ui.html");
        System.out.println("===========================================");
    }

}