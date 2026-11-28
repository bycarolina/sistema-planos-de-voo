package com.pas.planosvoo.domain.entities;

import com.pas.planosvoo.domain.vo.SlotHorario;
import java.util.Objects;
import java.util.UUID;

public class ReservaAerovia {
    private final UUID id;
    private final UUID planoVooId;
    private final String aeroviaId;
    private final int altitudePes;
    private final SlotHorario slot;

    public ReservaAerovia(UUID id, UUID planoVooId, String aeroviaId, int altitudePes, SlotHorario slot) {
        this.id = Objects.requireNonNullElseGet(id, UUID::randomUUID);
        this.planoVooId = Objects.requireNonNull(planoVooId);
        this.aeroviaId = Objects.requireNonNull(aeroviaId);
        this.altitudePes = altitudePes;
        this.slot = Objects.requireNonNull(slot);
    }

    public UUID getId() { return id; }
    public UUID getPlanoVooId() { return planoVooId; }
    public String getAeroviaId() { return aeroviaId; }
    public int getAltitudePes() { return altitudePes; }
    public SlotHorario getSlot() { return slot; }
}
