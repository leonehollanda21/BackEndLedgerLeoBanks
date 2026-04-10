package com.leobanksledger.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;


@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI ledgerOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("LeoBanks — Ledger Service API")
                        .description("Motor transacional do Core Banking: controle de contas, saldos e movimentações financeiras.")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("LeoBanks Team")
                                .email("dev@leobanks.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server().url("http://localhost:8081/api").description("Local Development"),
                        new Server().url("https://api.leobanks.com/ledger").description("Production")
                ));
    }
}
