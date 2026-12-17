package com.example.demo;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 广药职附属医院官网 Demo 启动类
 * <p>
 * 广东食品药品职业学院 · 软件技术1班 · 125616112113
 * 项目地址：https://github.com/iamhcfhsgl/gfpc-hospital-web
 * </p>
 *
 * @author anxy
 */
@SpringBootApplication
@MapperScan({"com.example.demo.classlist.mapper", "com.example.demo.admin.mapper", "com.example.demo.message.mapper", "com.example.demo.content.mapper"})
public class DemoApplication {
	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}
}
