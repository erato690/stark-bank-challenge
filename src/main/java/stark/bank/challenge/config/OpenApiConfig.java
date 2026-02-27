package stark.bank.challenge.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${spring.profiles.active:local}")
    private String activeProfile;

    @Bean
    public OpenAPI customOpenAPI() {
        OpenAPI openAPI = new OpenAPI()
                .info(new Info()
                        .title("Stark Bank Challenge API")
                        .version("1.0.0")
                        .description("API for Stark Bank Backend Developer Challenge - Invoice and Transfer Management")
                        .contact(new Contact()
                                .name("Rafael")
                                .email("rafael.oliveira.macena@gmail.com")))
                .addSecurityItem(new SecurityRequirement().addList("X-API-Key"))
                .components(new io.swagger.v3.oas.models.Components()
                        .addSecuritySchemes("X-API-Key", new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .name("X-API-Key")));

        // Configurar servidor HTTPS em produção
        if ("prod".equals(activeProfile)) {
            openAPI.servers(List.of(
                    new Server().url("https://stark-bank-challenge-api.scientiam.com.br").description("Production Server")
            ));
        }

        return openAPI;
    }
}
