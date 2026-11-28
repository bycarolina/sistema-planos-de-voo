package com.pas.planosvoo.domain.entities;

import com.pas.planosvoo.domain.vo.SlotHorario;
import java.util.Objects;
import java.util.UUID;

public class ReservaVaga {
    private final UUID id;
    private final UUID planoVooId;
    private final String aeroportoCodigo;
    private final int numeroVaga;
    private final SlotHorario slot;

    public ReservaVaga(UUID id, UUID planoVooId, String aeroportoCodigo, int numeroVaga, SlotHorario slot) {
        this.id = Objects.requireNonNullElseGet(id, UUID::randomUUID);
        this.planoVooId = Objects.requireNonNull(planoVooId);
        this.aeroportoCodigo = Objects.requireNonNull(aeroportoCodigo);
        this.numeroVaga = numeroVaga;
        this.slot = Objects.requireNonNull(slot);
    }

    public UUID getId() { return id; }
    public UUID getPlanoVooId() { return planoVooId; }
    public String getAeroportoCodigo() { return aeroportoCodigo; }
    public int getNumeroVaga() { return numeroVaga; }
    public SlotHorario getSlot() { return slot; }
}
