package com.tingchenggis.tingcheng;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * 滁州亭城GIS系统主启动类 - 综合版
 * 
 * 整合GIS技术实现与滁州亭城文化内容
 * 
 * @author TingChengGIS
 * @version 1.0.0
 */
@SpringBootApplication
public class TingChengGISTingChengApplication extends SpringBootServletInitializer {

    public static void main(String[] args) {
        SpringApplication.run(TingChengGISTingChengApplication.class, args);
    }

    /**
     * 外部 Tomcat 启动入口：容器加载 war 时调用
     */
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(TingChengGISTingChengApplication.class);
    }

}