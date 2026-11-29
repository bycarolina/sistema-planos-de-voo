package com.pas.registro.adapter.out.persistence.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "registros_planos_voo")
public class RegistroPlanoVooJpaEntity {

    @Id
    private UUID eventId;

    @Column(nullable = false, unique = true)
    private UUID planoId;

    @Column(nullable = false)
    private String criador;

    @Column(nullable = false)
    private Instant aprovadoEm;

    @Column(nullable = false)
    private Instant registradoEm;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    protected RegistroPlanoVooJpaEntity() {}

    public UUID getEventId() { return eventId; }
    public UUID getPlanoId() { return planoId; }
    public String getCriador() { return criador; }
    public Instant getAprovadoEm() { return aprovadoEm; }
    public Instant getRegistradoEm() { return registradoEm; }
    public String getPayload() { return payload; }
}