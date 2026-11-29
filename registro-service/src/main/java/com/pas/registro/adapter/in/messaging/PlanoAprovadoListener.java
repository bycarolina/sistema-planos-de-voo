package com.pas.registro.adapter.in.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pas.registro.application.port.in.RegistrarPlanoAprovadoUseCase;
import com.pas.registro.domain.model.RegistroPlanoVoo;
import com.pas.registro.infrastructure.config.RabbitMQConfig;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PlanoAprovadoListener {

    private static final Logger log =
            LoggerFactory.getLogger(PlanoAprovadoListener.class);

    private final ObjectMapper mapper;
    private final RegistrarPlanoAprovadoUseCase useCase;

    public PlanoAprovadoListener(
            ObjectMapper mapper,
            RegistrarPlanoAprovadoUseCase useCase) {
        this.mapper = mapper;
        this.useCase = useCase;
    }

    @RabbitListener(queues = RabbitMQConfig.FILA)
    public void receber(Message message) {

        String payload = new String(
                message.getBody(), StandardCharsets.UTF_8);

        PlanoAprovadoEvent evento;

        try {
            evento = mapper.readValue(payload, PlanoAprovadoEvent.class);
            validar(evento);

            if (!evento.eventId().toString().equals(
                    message.getMessageProperties().getMessageId())) {
                throw new IllegalArgumentException("messageId invalido");
            }

        } catch (Exception ex) {
            log.warn("INVALID_EVENT motivo={}", ex.getMessage());
            throw new AmqpRejectAndDontRequeueException(
                    "Evento invalido", ex);
        }

        useCase.executar(new RegistroPlanoVoo(
                evento.eventId(),
                evento.planoId(),
                evento.criador(),
                evento.occurredAt(),
                Instant.now(),
                payload));
    }

    private void validar(PlanoAprovadoEvent e) {

        if (e == null ||
                e.schemaVersion() != 1 ||
                e.eventId() == null ||
                e.planoId() == null ||
                e.occurredAt() == null ||
                vazio(e.criador()) ||
                vazio(e.pilotoId()) ||
                vazio(e.pilotoNome()) ||
                e.aeronave() == null ||
                vazio(e.aeronave().prefixo()) ||
                vazio(e.aeronave().categoria()) ||
                vazio(e.origemCodigo()) ||
                vazio(e.destinoCodigo()) ||
                e.dataHoraPartida() == null ||
                e.trechos() == null ||
                e.trechos().isEmpty()) {

            throw new IllegalArgumentException(
                    "Contrato de evento invalido");
        }

        int ordem = 1;

        for (var t : e.trechos()) {
            if (t == null ||
                    t.ordem() != ordem++ ||
                    vazio(t.aeroviaId()) ||
                    vazio(t.origemCodigo()) ||
                    vazio(t.destinoCodigo()) ||
                    t.altitudePes() <= 0 ||
                    t.horarioEntrada() == null ||
                    t.horarioChegada() == null ||
                    t.horarioSaida() == null ||
                    t.slotsAerovia() == null ||
                    t.slotsAerovia().isEmpty() ||
                    t.slotsVaga() == null) {
                throw new IllegalArgumentException("Trecho invalido");
            }

            if ("POUSO".equals(t.tipoPassagem())) {
                if (t.vagaPretendida() == null ||
                        t.vagaPretendida() <= 0 ||
                        t.tempoPermanenciaMinutos() <= 0 ||
                        t.slotsVaga().isEmpty()) {
                    throw new IllegalArgumentException("Pouso invalido");
                }
            } else if ("SOBREVOO".equals(t.tipoPassagem())) {
                if (t.vagaPretendida() != null ||
                        t.tempoPermanenciaMinutos() != 0 ||
                        !t.slotsVaga().isEmpty()) {
                    throw new IllegalArgumentException("Sobrevoo invalido");
                }
            } else {
                throw new IllegalArgumentException("Tipo de passagem invalido");
            }
        }
    }

    private boolean vazio(String valor) {
        return valor == null || valor.isBlank();
    }
}