package com.pas.planosvoo.adapter.out.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pas.planosvoo.application.port.out.messaging.PublicarPlanoAprovadoPort;
import com.pas.planosvoo.adapter.out.persistence.entity.EventoOutboxJpaEntity;
import com.pas.planosvoo.adapter.out.persistence.repository.SpringEventoOutboxRepository;
import com.pas.planosvoo.domain.model.*;
import com.pas.planosvoo.domain.enums.SituacaoPlano;
import com.pas.planosvoo.domain.enums.TipoPassagem;
import com.pas.planosvoo.domain.service.CalculadorSlotsService;
import com.pas.planosvoo.domain.vo.SlotHorario;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;

@Component
public class PublicarPlanoAprovadoAdapter implements PublicarPlanoAprovadoPort {

    private static final Logger log =
            LoggerFactory.getLogger(PublicarPlanoAprovadoAdapter.class);

    private final SpringEventoOutboxRepository repository;
    private final ObjectMapper objectMapper;
    private final CalculadorSlotsService calculadorSlots;

    public PublicarPlanoAprovadoAdapter(
            SpringEventoOutboxRepository repository,
            ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
        this.calculadorSlots = new CalculadorSlotsService();
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void publicar(PlanoVoo plano) {

        if (plano.getSituacao() != SituacaoPlano.APROVADO) {
            throw new IllegalArgumentException("Plano nao aprovado.");
        }

        if (repository.existsByPlanoId(plano.getId())) {
            return;
        }

        UUID eventId = UUID.randomUUID();

        PlanoAprovadoEvent evento = new PlanoAprovadoEvent(
                eventId,
                Instant.now(),
                1,
                plano.getId(),
                plano.getCriador(),
                plano.getPiloto().getIdentificador(),
                plano.getPiloto().getNome(),
                snapshotAeronave(plano.getAeronave()),
                plano.getOrigem().getCodigo(),
                plano.getDestino().getCodigo(),
                plano.getDataHoraPartida(),
                plano.getTrechos().stream().map(t ->
                    new PlanoAprovadoEvent.TrechoSnapshot(
                        t.ordem(),
                        t.aerovia().getIdentificador(),
                        t.aerovia().getOrigem().getCodigo(),
                        t.aerovia().getDestino().getCodigo(),
                        t.aerovia().getDistanciaKm(),
                        t.altitudePes(),
                        t.horarioEntrada(),
                        t.horarioChegada(),
                        t.tipoPassagem().name(),
                        t.vagaPretendida(),
                        t.tempoPermanenciaMinutos(),
                        t.horarioSaidaAeroportoDestino(),
                        snapshotSlots(calculadorSlots.calcularSlots(
                            t.horarioEntrada(), t.horarioChegada())),
                        t.tipoPassagem() == TipoPassagem.POUSO
                            ? snapshotSlots(calculadorSlots.calcularSlots(
                                t.horarioChegada(),
                                t.horarioSaidaAeroportoDestino()))
                            : List.of()
                    )
                ).toList()
        );

        try {
            String payload = objectMapper.writeValueAsString(evento);

            repository.saveAndFlush(new EventoOutboxJpaEntity(
                    eventId, plano.getId(), payload));

            log.info("EVENT_STORED eventId={} planoId={}",
                    eventId, plano.getId());

        } catch (JsonProcessingException ex) {
            throw new IllegalStateException(
                    "Falha ao serializar evento de aprovacao.", ex);
        }
    }

    private List<PlanoAprovadoEvent.SlotSnapshot> snapshotSlots(
            List<SlotHorario> slots) {
        return slots.stream()
                .map(s -> new PlanoAprovadoEvent.SlotSnapshot(
                        s.data().toString(), s.horaInicio()))
                .toList();
    }

    private PlanoAprovadoEvent.AeronaveSnapshot snapshotAeronave(Aeronave a) {

        String manutencao = null;
        String companhia = null;
        Integer passageiros = null;
        Double carga = null;

        if (a instanceof AeronaveParticular p) {
            manutencao = p.getEmpresaManutencao();
        } else if (a instanceof AeronaveComercialPassageiros p) {
            companhia = p.getCompanhiaAerea();
            passageiros = p.getCapacidadePassageiros();
        } else if (a instanceof AeronaveComercialCarga c) {
            companhia = c.getCompanhiaAerea();
            carga = c.getCapacidadeCargaToneladas();
        }

        return new PlanoAprovadoEvent.AeronaveSnapshot(
                a.getPrefixo(),
                a.getTipoCategoria(),
                a.getVelocidadeCruzeiroKmh(),
                a.getAutonomiaNominalKm(),
                manutencao,
                companhia,
                passageiros,
                carga
        );
    }
}