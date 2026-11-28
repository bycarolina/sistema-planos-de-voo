package com.pas.planosvoo.adapter.out.persistence.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
        name = "reservas_vaga",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_reserva_vaga_slot",
                columnNames = {"aeroporto_codigo", "numero_vaga", "data_slot", "hora_slot"}
        )
)
public class ReservaVagaJpaEntity {

    @Id
    private UUID id;

    @Column(name = "plano_voo_id", nullable = false)
    private UUID planoVooId;

    @Column(name = "aeroporto_codigo", nullable = false, length = 10)
    private String aeroportoCodigo;

    @Column(name = "numero_vaga", nullable = false)
    private int numeroVaga;

    @Column(name = "data_slot", nullable = false)
    private LocalDate dataSlot;

    @Column(name = "hora_slot", nullable = false)
    private int horaSlot;

    public ReservaVagaJpaEntity() {}

    public ReservaVagaJpaEntity(UUID id, UUID planoVooId, String aeroportoCodigo, int numeroVaga, LocalDate dataSlot, int horaSlot) {
        this.id = id;
        this.planoVooId = planoVooId;
        this.aeroportoCodigo = aeroportoCodigo;
        this.numeroVaga = numeroVaga;
        this.dataSlot = dataSlot;
        this.horaSlot = horaSlot;
    }

    public UUID getId() { return id; }
    public UUID getPlanoVooId() { return planoVooId; }
    public String getAeroportoCodigo() { return aeroportoCodigo; }
    public int getNumeroVaga() { return numeroVaga; }
    public LocalDate getDataSlot() { return dataSlot; }
    public int getHoraSlot() { return horaSlot; }
}
