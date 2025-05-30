package com.increff.pos.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.*;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.core.env.Environment;
import org.springframework.transaction.annotation.EnableTransactionManagement;
// todo : refactor component scan
@Configuration
@EnableTransactionManagement
@ComponentScan(basePackages = {
        "com.increff.pos.api",
        "com.increff.pos.config",
        "com.increff.pos.controller",
        "com.increff.pos.dao",
        "com.increff.pos.dto",
        "com.increff.pos.flow",
        "com.increff.pos.helpers",
        "com.increff.pos.model",
        "com.increff.pos.scheduler",
        "com.increff.pos.service",
        "com.increff.pos.util"
})
@PropertySources({
        @PropertySource("classpath:taken.properties"),
        @PropertySource("classpath:application.yml")
})
public class SpringConfig {

    @Autowired
    private Environment env;

    @Bean
    public static PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
        return new PropertySourcesPlaceholderConfigurer();
    }
}