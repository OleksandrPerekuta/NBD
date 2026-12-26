package com.operekuta.nbd.config;

import com.operekuta.nbd.cart.lifecycle.CartSessionInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final CartSessionInterceptor cartSessionInterceptor;

    public WebConfig(CartSessionInterceptor cartSessionInterceptor) {
        this.cartSessionInterceptor = cartSessionInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(cartSessionInterceptor);
    }
}
