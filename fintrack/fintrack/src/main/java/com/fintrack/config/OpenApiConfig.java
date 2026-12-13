package com.fintrack.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

import java.util.List;

@Configuration
@EnableAspectJAutoProxy
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("FinTrack API")
                        .version("1.0")
                        .description("Personal Financial Tracking & Budget Management System - Secure backend for managing income, expenses, budgets, recurring payments, currencies, and financial reports.")
                        .contact(new Contact()
                                .name("FinTrack Support")
                                .email("support@fintrack.com")
                                .url("https://fintrack.com/support"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new io.swagger.v3.oas.models.servers.Server()
                                .url("http://localhost:8080")
                                .description("Development server"),
                        new io.swagger.v3.oas.models.servers.Server()
                                .url("https://api.fintrack.com")
                                .description("Production server")
                ))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME,
                                new SecurityScheme()
                                        .name(SECURITY_SCHEME_NAME)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Enter JWT access token: Bearer <token>")))
                .tags(List.of(
                        new Tag().name("Authentication").description("User registration, login, token refresh, and logout"),
                        new Tag().name("Users").description("Current user profile management"),
                        new Tag().name("Transactions").description("Income and expense transaction CRUD, filter, and search"),
                        new Tag().name("Categories").description("Income and expense category management"),
                        new Tag().name("Budgets").description("Monthly and category-based budget management with alerts"),
                        new Tag().name("Recurring Payments").description("Recurring payment schedules with idempotent processing"),
                        new Tag().name("Currency").description("Multi-currency exchange rates and conversion"),
                        new Tag().name("Dashboard").description("Financial analytics and summary data"),
                        new Tag().name("Reports").description("PDF and CSV report generation"),
                        new Tag().name("Files").description("GridFS file upload, download, and management")
                ));
    }
}
