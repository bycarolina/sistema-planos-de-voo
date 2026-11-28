package com.pas.planosvoo.adapter.in.rest.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record DefinirPercursoRequest(
        @NotEmpty(message = "Informe ao menos um trecho no percurso.")
        @Valid List<TrechoRequest> trechos
) {}
