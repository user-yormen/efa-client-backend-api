package com.api.efa.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Value("${keycloak.auth-server-url}")
    private String authServerUrl;

    @Value("${keycloak.realm}")
    private String realm;
    private static final String SECURITY_SCHEME_NAME = "keycloak";

    @Bean
    public OpenAPI customOpenAPI() {
        // 1. Create the security scheme
        SecurityScheme securityScheme = new SecurityScheme()
                .name(SECURITY_SCHEME_NAME)
                .type(SecurityScheme.Type.OAUTH2)
                .scheme("bearer")
                .bearerFormat("JWT")
                .flows(new OAuthFlows()
                        .password(new OAuthFlow()
                                .tokenUrl(authServerUrl + "/realms/" + realm + "/protocol/openid-connect/token")
                                .refreshUrl(authServerUrl + "/realms/" + realm + "/protocol/openid-connect/token")
                                .scopes(new Scopes()
                                        .addString("openid", "OpenID Connect")
                                        .addString("profile", "User profile")
                                        .addString("email", "Email address")
                                        .addString("roles", "User roles"))));

        // 2. Create the components
        Components components = new Components()
                .addSecuritySchemes(SECURITY_SCHEME_NAME, securityScheme);

        // 3. Create the security requirement
        SecurityRequirement securityRequirement = new SecurityRequirement()
                .addList(SECURITY_SCHEME_NAME);

        // 4. Build the complete OpenAPI object
        return new OpenAPI()
                .info(new Info()
                        .title("EFA Application API Documentation")
                        .version("1.0")
                        .description("API documentation for the EFA Application")
                        .contact(new Contact()
                                .name("Customer Support")
                                .email("support@enscriptgh.com")))
                .components(components)
                .addSecurityItem(securityRequirement);
    }
}