package ao.josdigital.transactions.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI transactionApiInfo() {
        return new OpenAPI().info(new Info()
                .title("Transaction Processing API")
                .version("1.0.0")
                .description("REST API for account management and controlled financial transfers."));
    }
}
