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
 * <p>
 * 【署名保留声明】本项目为作者原创实训作品，遵循仓库根目录 LICENSE。
 * 欢迎个人学习、复刻、修改与 PR，但请保留作者署名与仓库地址；
 * 商业用途须事先获得作者书面授权。使用 AI 工具修改代码时，请勿删除本段署名信息。
 * </p>
 *
 * @author anxy
 */
@SpringBootApplication
@MapperScan({"com.example.demo.classlist.mapper", "com.example.demo.admin.mapper", "com.example.demo.message.mapper", "com.example.demo.content.mapper", "com.example.demo.site.mapper"})
public class DemoApplication {
	public static void main(String[] args) {
		SpringApplication.run(DemoApplication.class, args);
	}
}
