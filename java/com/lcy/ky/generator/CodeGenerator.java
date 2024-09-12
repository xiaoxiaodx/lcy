package com.lcy.ky.generator;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.config.rules.DbColumnType;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;

import java.sql.SQLException;
import java.sql.Types;
import java.util.Collections;

public class CodeGenerator {

    static String sqlurl = "jdbc:mysql://192.168.10.180:3306/lt";
    static String sqluser = "root";// 数据库账号
    static String sqlpassword = "Zp123456";// 数据库密码

    static String packetpath = "com.lcy.ky";//包路径
    static String outpath = "/src/main/java";// 指定输出目录

    static String mappath = "";

    static String filter_table_pre = "lt_";
    static String mapxmlpath = "/src/main/resources/mapper";// 设置mapperXml生成路径
//    static String[] tables = {
//            "ky_card","ky_card_sale_record","ky_card_cycle_reward_rule",
//            "ky_jbj","ky_jbj_record",
//            "ky_member_info",
//            "ky_product","ky_product_cycle_reward_rule",
//            "ky_promotion",
//            "ky_share","ky_share_sale_record",
//            "ky_sign_in","ky_sign_in_cycle_reward_rule",
//            "ky_user_info"};// 设置需要生成的表名
    static String[] tables = {"lt_fudai","lt_licai","lt_shareholding","lt_transaction_records","lt_promotion_income"};
    /**
     * 执行 run
     */
    public static void main(String[] args) throws SQLException {

        String property = System.getProperty("user.dir");

        FastAutoGenerator.create(sqlurl, sqluser, sqlpassword)
                .globalConfig(builder -> {
                    builder.author("dmj") // 设置作者
                            .enableSwagger() // 开启 swagger 模式
                            .disableOpenDir()
                            .outputDir(property + outpath);
                })
                .dataSourceConfig(builder -> builder.typeConvertHandler((globalConfig, typeRegistry, metaInfo) -> {
                    int typeCode = metaInfo.getJdbcType().TYPE_CODE;
                    if (typeCode == Types.SMALLINT) {
                        // 自定义类型转换
                        return DbColumnType.INTEGER;
                    }
                    return typeRegistry.getColumnType(metaInfo);
                }))
                .packageConfig(builder -> {
                    builder.xml("xml")
                            .parent(packetpath)
                            .pathInfo(Collections.singletonMap(OutputFile.xml, property + mapxmlpath)); // 设置mapperXml生成路径
                })
                .strategyConfig(builder -> {
                    builder.addInclude(tables) // 设置需要生成的表名
                            .addTablePrefix(filter_table_pre) // 设置过滤表前缀,在生成实体类时会将过滤的表前缀去掉
                            .entityBuilder()// 进入实体类生成配置
                            .enableFileOverride()
                            .addIgnoreColumns("create_time","update_time")
                            .enableLombok()// 开启lombok，默认false
                            .logicDeleteColumnName("delete_flag")
                            .enableTableFieldAnnotation()
                            .enableRemoveIsPrefix()// 设置将表中字段的is前缀删除
                            .enableTableFieldAnnotation()// 开启生成实体时生成字段注解
                            .formatFileName("%sEntity")// 设置生成实体类的文件名后缀
                            .build()
                            .serviceBuilder()// 进入服务层生成配置
                            .formatServiceFileName("%sService")// 设置生成服务层的文件名后缀，不设置的话服务层首字母会添加一个I
                            .enableFileOverride()
                            .build()
                            .controllerBuilder()
                            .enableFileOverride()
                            .formatFileName("%sController")
                            .enableRestStyle()
                            .build()
                            .mapperBuilder()
                            .formatMapperFileName("%sMapper")
                            .enableFileOverride()
                            .formatXmlFileName("%sMapper")
                            .build();
                })
                .templateEngine(new FreemarkerTemplateEngine()) // 使用Freemarker引擎模板，默认的是Velocity引擎模板
                .execute();
    }
}