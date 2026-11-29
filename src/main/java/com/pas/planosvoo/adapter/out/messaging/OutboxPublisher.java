package com.pas.planosvoo.adapter.out.messaging;

import com.pas.planosvoo.adapter.out.persistence.entity.EventoOutboxJpaEntity;
import com.pas.planosvoo.adapter.out.persistence.repository.SpringEventoOutboxRepository;
import com.pas.planosvoo.infrastructure.config.RabbitMQConfig;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OutboxPublisher {

    private static final Logger log =
            LoggerFactory.getLogger(OutboxPublisher.class);

    private final SpringEventoOutboxRepository repository;
    private final RabbitTemplate rabbitTemplate;

    public OutboxPublisher(
            SpringEventoOutboxRepository repository,
            RabbitTemplate rabbitTemplate) {
        this.repository = repository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Scheduled(fixedDelay = 5000, initialDelay = 5000)
    public void publicarPendentes() {

        for (EventoOutboxJpaEntity evento :
                repository.findTop20ByPublicadoEmIsNullOrderByCriadoEmAsc()) {

            try {
                publicar(evento);
            } catch (Exception ex) {
                log.warn("PUBLICATION_UNCONFIRMED eventId={} motivo={}",
                        evento.getEventId(), ex.getMessage());
                break;
            }
        }
    }

    private void publicar(EventoOutboxJpaEntity evento) throws Exception {

        String eventId = evento.getEventId().toString();

        MessageProperties properties = new MessageProperties();
        properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        properties.setContentEncoding("UTF-8");
        properties.setMessageId(eventId);
        properties.setDeliveryMode(MessageDeliveryMode.PERSISTENT);

        Message message = new Message(
                evento.getPayload().getBytes(StandardCharsets.UTF_8),
                properties);

        CorrelationData correlation = new CorrelationData(eventId);

        rabbitTemplate.send(
                RabbitMQConfig.EXCHANGE,
                "",
                message,
                correlation
        );

        CorrelationData.Confirm confirm =
                correlation.getFuture().get(2, TimeUnit.SECONDS);

        if (!confirm.isAck() || correlation.getReturned() != null) {
            throw new IllegalStateException(
                    "Publicacao rejeitada ou sem rota.");
        }

        evento.marcarPublicado();
        repository.saveAndFlush(evento);

        log.info("PUBLICATION_CONFIRMED eventId={} planoId={}",
                eventId, evento.getPlanoId());
    }
}