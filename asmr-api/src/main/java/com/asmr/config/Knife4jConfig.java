package com.asmr.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.plugins.Docket;

/**
 * Knife4j / Swagger 文档配置
 *
 * @author asmr-team
 */
@Configuration
public class Knife4jConfig {

    /**
     * API 文档配置
     *
     * @return Docket
     */
    @Bean
    public Docket defaultApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                // API 文档信息
                .apiInfo(apiInfo())
                // 分组名称
                .groupName("ASMR Platform API")
                .select()
                // 扫描指定包下的 Controller
                .apis(RequestHandlerSelectors.basePackage("com.asmr.controller"))
                // 扫描所有路径
                .paths(PathSelectors.any())
                .build();
    }

    /**
     * API 文档描述信息
     *
     * @return ApiInfo
     */
    private ApiInfo apiInfo() {
        return new ApiInfoBuilder()
                .title("ASMR 平台 API 文档")
                .description("ASMR 视频平台后端接口文档")
                .version("1.0.0")
                .contact(new Contact("asmr-team", "https://github.com/asmr-team", "admin@asmr.com"))
                .build();
    }
}
