package com.example.demo.tools;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.rules.DateType;
import com.baomidou.mybatisplus.generator.engine.VelocityTemplateEngine;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 代码生成器（随手工具，不参与启动，也不在业务链路里）。
 *
 * <p>作用：按数据库表批量生成 entity / mapper / service / serviceImpl / controller，
 * 适合手工新增一个业务模块时先铺好骨架，再按需改细。日常增删改查直接让 AI 写也更快，
 * 这个类留着当作“没有 AI 时的手工入口”。</p>
 *
 * <h3>用法</h3>
 * <pre>
 * # 1) 生成某个表到一个业务包（最常用）
 * java -cp target/classes com.example.demo.tools.CodeGen com.example.demo.notice NOTICE
 *
 * # 2) 一次生成多张表（逗号分隔）
 * java -cp target/classes com.example.demo.tools.CodeGen com.example.demo.content NOTICE,HEALTH_ARTICLE
 *
 * # 3) 不带参数 = 用默认包、默认库里的全部表
 * java -cp target/classes com.example.demo.tools.CodeGen
 * </pre>
 *
 * <h3>可覆盖的环境变量</h3>
 * <ul>
 *     <li>{@code DEMO_DB_URL} 默认 {@code jdbc:mysql://localhost:3306/hosi?...}</li>
 *     <li>{@code DEMO_DB_USER} 默认 {@code root}</li>
 *     <li>{@code DEMO_DB_PASSWORD} 默认取本机演示库口令</li>
 *     <li>{@code DEMO_GEN_OUT} 输出目录，默认 {@code <项目根>/src/main/java}</li>
 *     <li>{@code DEMO_GEN_AUTHOR} 默认 {@code anxy}</li>
 * </ul>
 *
 * <p>注意：生成器会覆盖同名文件，改过的业务代码请先提交或另存，避免被模板冲掉。</p>
 *
 * @author anxy
 * @since 2026-12-16
 */
public class CodeGen {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/hosi?useUnicode=true&characterEncoding=utf-8"
                    + "&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&useAffectedRows=true";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "@hsyh160226X";
    private static final String DEFAULT_PACKAGE = "com.example.demo.generated";

    public static void main(String[] args) {
        String parentPackage = args.length > 0 && !args[0].isBlank() ? args[0].trim() : DEFAULT_PACKAGE;
        List<String> tables = new ArrayList<>();
        if (args.length > 1 && !args[1].isBlank()) {
            Arrays.stream(args[1].split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .forEach(tables::add);
        }

        String url = env("DEMO_DB_URL", DEFAULT_URL);
        String user = env("DEMO_DB_USER", DEFAULT_USER);
        String password = env("DEMO_DB_PASSWORD", DEFAULT_PASSWORD);
        String author = env("DEMO_GEN_AUTHOR", "anxy");
        String outputDir = env("DEMO_GEN_OUT", defaultOutputDir());

        System.out.println("[CodeGen] 输出目录：" + outputDir);
        System.out.println("[CodeGen] 根包    ：" + parentPackage);
        System.out.println("[CodeGen] 表      ：" + (tables.isEmpty() ? "全部" : String.join(", ", tables)));

        FastAutoGenerator generator = FastAutoGenerator.create(url, user, password)
                .globalConfig(builder -> builder
                        .author(author)
                        .outputDir(outputDir)
                        .dateType(DateType.TIME_PACK)
                        .commentDate("yyyy-MM-dd")
                        .disableOpenDir())
                .packageConfig(builder -> builder
                        .parent(parentPackage)
                        .entity("entity")
                        .mapper("mapper")
                        .service("service")
                        .serviceImpl("service.impl")
                        .controller("controller")
                        .xml("mapper.xml"))
                .strategyConfig(builder -> {
                    builder.addTablePrefix("t_");
                    if (!tables.isEmpty()) {
                        builder.addInclude(tables);
                    }
                    builder.entityBuilder()
                            .enableLombok()
                            .enableTableFieldAnnotation()
                            .logicDeleteColumnName("deleted")
                            .versionColumnName("version");
                    builder.controllerBuilder()
                            .enableHyphenStyle()
                            .enableRestStyle();
                    builder.serviceBuilder()
                            .formatServiceFileName("I%sService")
                            .formatServiceImplFileName("%sServiceImpl");
                })
                .templateEngine(new VelocityTemplateEngine());

        generator.execute();
        System.out.println("[CodeGen] 完成，记得把 mapper.xml 移到 resources 下并确认 @MapperScan 覆盖了新包。");
    }

    private static String env(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    private static String defaultOutputDir() {
        Path base = Paths.get(System.getProperty("user.dir", "."));
        Path src = base.resolve("src/main/java");
        if (Files.isDirectory(src)) {
            return src.toString();
        }
        return base.toAbsolutePath().toString();
    }
}
