package com.example.demo.tools;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.rules.DateType;
import com.baomidou.mybatisplus.generator.engine.VelocityTemplateEngine;


public class CodeGen {
    public static void main(String[] args) {
        FastAutoGenerator.create(
                "jdbc:mysql://localhost:3306/hosi?useUnicode=true&characterEncoding=utf-8&useSSL=true&serverTimezone=UTC&useAffectedRows=true",
                "root",
                "@hsyh160226X")
            .globalConfig(builder -> builder
                    .author("anxy")                 // 作者
                    .outputDir("D:\\src\\main\\java")   // 生成目录
                    .enableSwagger()                    // swagger 注解
                    .dateType(DateType.ONLY_DATE))
            .packageConfig(builder -> builder
                    .parent("com.example.demo.classlist")                 // 根包
                    .entity("entity")
                    .mapper("mapper")
                    .service("service")
                    .serviceImpl("service.impl")
                    .xml("mapper.xml"))
            .strategyConfig(builder -> builder
                    .addInclude("CLASS_LIST")        // 要生成的表，不写表示全部
                    .addTablePrefix("t_")               // 去掉表前缀
                    .entityBuilder()
                        .enableLombok()                 // Lombok
                        .enableTableFieldAnnotation()   // @TableField
                    .controllerBuilder()
                        .enableHyphenStyle()            // 连字符路径
                        .enableRestStyle())             // @RestController
            .templateEngine(new VelocityTemplateEngine()) // 模板引擎
            .execute();
    }
}

