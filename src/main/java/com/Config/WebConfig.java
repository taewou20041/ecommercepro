package com.Config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AdminClienteInterceptor adminClienteInterceptor;

    public WebConfig(AdminClienteInterceptor adminClienteInterceptor) {
        this.adminClienteInterceptor = adminClienteInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminClienteInterceptor)
                .addPathPatterns("/", "/carrito", "/carrito/**", "/mi-cuenta", "/mis-pedidos");
    }
}

