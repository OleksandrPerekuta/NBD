package com.operekuta.nbd.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "NBD Store API",
                version = "1.0",
                description = "Product catalogue, user sessions, shopping carts, checkout, and order history."
        ),
        tags = {
                @Tag(name = "Products", description = "Public product catalogue endpoints"),
                @Tag(name = "Cart", description = "Session-based shopping cart endpoints"),
                @Tag(name = "Checkout", description = "Checkout endpoints"),
                @Tag(name = "Orders", description = "Authenticated purchase history endpoints"),
                @Tag(name = "Session", description = "Session status endpoints"),
                @Tag(name = "Authentication", description = "Registration and login pages")
        }
)
@SecurityScheme(
        name = "sessionCookie",
        type = SecuritySchemeType.APIKEY,
        in = SecuritySchemeIn.COOKIE,
        paramName = "SESSION",
        description = "Spring Session cookie created after login"
)
public class OpenApiConfig {
}
