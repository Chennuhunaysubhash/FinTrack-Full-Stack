package com.fintrack.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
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
                        .description("REST API for FinTrack, a personal finance management application. Provides authentication and profile operations; transaction and category management; budgets and alerts; recurring payments; dashboard analytics; currency conversion; PDF and CSV reports; and receipt or invoice file management. MongoDB stores application data, while MongoDB GridFS stores uploaded file content. Protected operations use stateless JWT bearer authentication. See each operation for its request parameters, schemas, and security requirements.")
                        .contact(new Contact()
                                .name("FinTrack Project")
                                .url("https://github.com/Chennuhunaysubhash/FinTrack-Full-Stack")))
                .servers(List.of(
                        new io.swagger.v3.oas.models.servers.Server()
                                .url("http://localhost:8080")
                                .description("Local development server")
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
                        new Tag().name("Authentication").description("Register accounts, authenticate users, refresh tokens, and log out."),
                        new Tag().name("Users").description("Manage the current user's profile, password, two-factor authentication, and account."),
                        new Tag().name("Transactions").description("Create and manage income and expense records, with search, filtering, and pagination."),
                        new Tag().name("Categories").description("Manage personal categories and access built-in income and expense categories."),
                        new Tag().name("Budgets").description("Set period-based budgets and review utilization, summaries, and spending alerts."),
                        new Tag().name("Recurring Payments").description("Create and manage recurring payment schedules, including pause, resume, status, and frequency operations."),
                        new Tag().name("Currency").description("View available exchange rates and convert amounts between supported currencies."),
                        new Tag().name("Dashboard").description("Retrieve financial summaries, monthly trends, category totals, budget usage, and recent transactions."),
                        new Tag().name("Reports").description("Generate financial reports in PDF and CSV formats for selected periods."),
                        new Tag().name("Files").description("Upload, list, download, and delete transaction documents stored with MongoDB GridFS.")
                ));
    }
}
