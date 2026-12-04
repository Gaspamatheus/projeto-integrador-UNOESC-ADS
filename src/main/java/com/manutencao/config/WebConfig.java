package com.manutencao.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.HandlerTypePredicate;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Coloca todos os endpoints REST sob o prefixo {@code /api} (ex.: /api/equipamentos).
 * Assim as rotas da API não se misturam com as telas do app web, que é servido na raiz (/).
 * O Swagger continua em /swagger-ui.html.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    public static final String PREFIXO_API = "/api";

    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        configurer.addPathPrefix(PREFIXO_API,
                HandlerTypePredicate.forBasePackage("com.manutencao.controller"));
    }
}
