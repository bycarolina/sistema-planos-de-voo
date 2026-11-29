package com.pas.planosvoo.infrastructure.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@org.springframework.scheduling.annotation.EnableScheduling
public class RabbitMQConfig {

    public static final String EXCHANGE = "planos.v1.aprovados";
    public static final String FILA = "planos.v1.aprovados.registro";
    public static final String DEAD_EXCHANGE = "planos.v1.dead";
    public static final String DLQ = "planos.v1.aprovados.registro.dlq";

    @Bean
    public Declarables topologiaPlanos() {
        FanoutExchange exchange = new FanoutExchange(EXCHANGE, true, false);
        FanoutExchange deadExchange = new FanoutExchange(DEAD_EXCHANGE, true, false);

        Queue fila = QueueBuilder.durable(FILA)
                .deadLetterExchange(DEAD_EXCHANGE)
                .build();

        Queue dlq = QueueBuilder.durable(DLQ).build();

        return new Declarables(
                exchange,
                deadExchange,
                fila,
                dlq,
                BindingBuilder.bind(fila).to(exchange),
                BindingBuilder.bind(dlq).to(deadExchange)
        );
    }
}