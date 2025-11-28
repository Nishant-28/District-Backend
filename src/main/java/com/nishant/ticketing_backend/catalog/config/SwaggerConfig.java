package com.nishant.ticketing_backend.catalog.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI ticketingApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Ticketing Backend API")
                        .description("API for District - Ticket to Your Destination")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Nishant")
                                .email("inet.nishant@gmail.com"))
                        .license(new License()
                                .name("MIT")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Development server"),
                        new Server().url("https://api.your-domain.com").description("Production server")
                ));
    }
}
