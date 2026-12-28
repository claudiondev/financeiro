package com.claudio.financeiro.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final RateLimitInterceptor rateLimitInterceptor;
    private final DemoReadOnlyInterceptor demoReadOnlyInterceptor;

    public WebConfig(RateLimitInterceptor rateLimitInterceptor, DemoReadOnlyInterceptor demoReadOnlyInterceptor) {
        this.rateLimitInterceptor = rateLimitInterceptor;
        this.demoReadOnlyInterceptor = demoReadOnlyInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Endpoints sem autenticação sujeitos a tentativa e erro ou a excesso de chamadas
        registry.addInterceptor(rateLimitInterceptor)
                .addPathPatterns("/auth/login", "/auth/recuperar-senha", "/auth/redefinir-senha");

        // /auth/** fica de fora: é onde o próprio /auth/demo vive, e nenhum outro endpoint
        // de auth muda dado do usuário demo (login/registro/recuperação são de outra conta).
        registry.addInterceptor(demoReadOnlyInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/auth/**");
    }
}
