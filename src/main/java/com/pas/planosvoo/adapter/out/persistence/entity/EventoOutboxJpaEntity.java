package com.pas.planosvoo.adapter.out.persistence.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "eventos_outbox")
public class EventoOutboxJpaEntity {

    @Id
    private UUID eventId;

    @Column(nullable = false, unique = true)
    private UUID planoId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Column(nullable = false)
    private Instant criadoEm;

    private Instant publicadoEm;

    protected EventoOutboxJpaEntity() {}

    public EventoOutboxJpaEntity(UUID eventId, UUID planoId, String payload) {
        this.eventId = eventId;
        this.planoId = planoId;
        this.payload = payload;
        this.criadoEm = Instant.now();
    }

    public UUID getEventId() { return eventId; }
    public UUID getPlanoId() { return planoId; }
    public String getPayload() { return payload; }
    public Instant getCriadoEm() { return criadoEm; }
    public Instant getPublicadoEm() { return publicadoEm; }

    public void marcarPublicado() {
        this.publicadoEm = Instant.now();
    }
}