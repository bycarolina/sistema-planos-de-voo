package com.pas.planosvoo.adapter.out.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
        name = "reservas_aerovia",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_reserva_aerovia_slot",
                columnNames = {"aerovia_id", "altitude_pes", "data_slot", "hora_slot"}
        )
)
public class ReservaAeroviaJpaEntity {

    @Id
    private UUID id;

    @Column(name = "plano_voo_id", nullable = false)
    private UUID planoVooId;

    @Column(name = "aerovia_id", nullable = false, length = 20)
    private String aeroviaId;

    @Column(name = "altitude_pes", nullable = false)
    private int altitudePes;

    @Column(name = "data_slot", nullable = false)
    private LocalDate dataSlot;

    @Column(name = "hora_slot", nullable = false)
    private int horaSlot;

    public ReservaAeroviaJpaEntity() {}

    public ReservaAeroviaJpaEntity(UUID id, UUID planoVooId, String aeroviaId, int altitudePes, LocalDate dataSlot, int horaSlot) {
        this.id = id;
        this.planoVooId = planoVooId;
        this.aeroviaId = aeroviaId;
        this.altitudePes = altitudePes;
        this.dataSlot = dataSlot;
        this.horaSlot = horaSlot;
    }

    public UUID getId() { return id; }
    public UUID getPlanoVooId() { return planoVooId; }
    public String getAeroviaId() { return aeroviaId; }
    public int getAltitudePes() { return altitudePes; }
    public LocalDate getDataSlot() { return dataSlot; }
    public int getHoraSlot() { return horaSlot; }
}
