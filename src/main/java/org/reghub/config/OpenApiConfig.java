package org.reghub.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

  @Bean
  public OpenAPI openAPI() {
    var bearerScheme =
        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT");
    return new OpenAPI()
        .info(
            new Info()
                .title("RegHub API")
                .description("Multi-tenant invitation-based athlete onboarding platform")
                .version("1.0"))
        .components(new Components().addSecuritySchemes("authenticated", bearerScheme))
        .addSecurityItem(new SecurityRequirement().addList("authenticated"));
  }
}
