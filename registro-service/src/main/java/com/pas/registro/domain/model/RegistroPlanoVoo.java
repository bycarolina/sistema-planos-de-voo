package com.pas.registro.domain.model;

import java.time.Instant;
import java.util.UUID;

public record RegistroPlanoVoo(
        UUID eventId,
        UUID planoId,
        String criador,
        Instant aprovadoEm,
        Instant registradoEm,
        String payload
) {}