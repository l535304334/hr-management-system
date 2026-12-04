package com.company.hrmanagementsystem;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.engine.VelocityTemplateEngine;

import java.util.Collections;

/**
 * MyBatis-Plus代码生成器（最终无错版）
 * 运行main方法即可自动生成所有基础代码
 */
public class CodeGenerator {

    public static void main(String[] args) {
        System.out.println("开始生成代码...");

        FastAutoGenerator.create("jdbc:mysql://localhost:3306/hr_management_system?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false",
                        "root", "Lai20050802@")

                // 全局配置
                .globalConfig(builder -> {
                    builder.author("2307")
                            .outputDir(System.getProperty("user.dir") + "/src/main/java")
                            .disableOpenDir()
                            .commentDate("yyyy-MM-dd");
                })

                // 包配置
                .packageConfig(builder -> {
                    builder.parent("com.company.hrmanagementsystem")
                            .entity("entity")
                            .mapper("mapper")
                            .service("service")
                            .serviceImpl("service.impl")
                            .controller("controller")
                            .pathInfo(Collections.singletonMap(OutputFile.xml,
                                    System.getProperty("user.dir") + "/src/main/resources/mapper"));
                })

                // 策略配置（核心，这部分是之前修复的关键）
                .strategyConfig(builder -> {
                    builder.addInclude("sys_user", "sys_role", "sys_user_role",
                                    "department", "employee", "attendance",
                                    "leave_application", "salary", "contract")
                            .addTablePrefix("sys_")

                            // 实体类策略
                            .entityBuilder()
                            .enableLombok()
                            .enableTableFieldAnnotation()
                            // ✅ 关键修复：完全删除这两行！
                            // 因为我们的数据库表中没有deleted和version字段

                            // Mapper策略
                            .mapperBuilder()
                            .enableMapperAnnotation()
                            .enableBaseResultMap()
                            .enableBaseColumnList()

                            // Service策略
                            .serviceBuilder()
                            .formatServiceFileName("%sService")
                            .formatServiceImplFileName("%sServiceImpl")

                            // Controller策略
                            .controllerBuilder()
                            .enableRestStyle()
                            .enableHyphenStyle();
                })

                // 使用默认的Velocity模板引擎
                .templateEngine(new VelocityTemplateEngine())

                // 执行生成
                .execute();

        System.out.println("========== 代码生成完成 ==========");
        System.out.println("请检查以下目录是否生成了对应文件：");
        System.out.println("实体类：src/main/java/com/company/hrmanagementsystem/entity");
        System.out.println("Mapper：src/main/java/com/company/hrmanagementsystem/mapper");
        System.out.println("Service：src/main/java/com/company/hrmanagementsystem/service");
        System.out.println("Controller：src/main/java/com/company/hrmanagementsystem/controller");
        System.out.println("Mapper.xml：src/main/resources/mapper");
    }
}