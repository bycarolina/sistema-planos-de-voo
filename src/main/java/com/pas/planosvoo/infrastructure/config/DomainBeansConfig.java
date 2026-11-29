package com.pas.planosvoo.infrastructure.config;

import com.pas.planosvoo.domain.service.AlocadorRecursosService;
import com.pas.planosvoo.domain.service.CalculadorSlotsService;
import com.pas.planosvoo.domain.service.ValidadorPlanoVooService;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.info.Info;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DomainBeansConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public CalculadorSlotsService calculadorSlotsService() {
        return new CalculadorSlotsService();
    }

    @Bean
    public ValidadorPlanoVooService validadorPlanoVooService(CalculadorSlotsService calculadorSlotsService) {
        return new ValidadorPlanoVooService(calculadorSlotsService);
    }

    @Bean
    public AlocadorRecursosService alocadorRecursosService(CalculadorSlotsService calculadorSlotsService) {
        return new AlocadorRecursosService(calculadorSlotsService);
    }

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .components(new Components()
                        .addSecuritySchemes("basicAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("basic")))
                .addSecurityItem(new SecurityRequirement()
                        .addList("basicAuth"))
                .info(new Info()
                        .title("API REST - Sistema de Gestao de Planos de Voo")
                        .version("1.0.0")
                        .description("Backend estruturado em Arquitetura Hexagonal (Ports & Adapters), DDD e SOLID. Data de referencia para demonstracao: 2026-12-15."));
    }
}
