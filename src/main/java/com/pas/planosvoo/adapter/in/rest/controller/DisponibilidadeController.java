package com.pas.planosvoo.adapter.in.rest.controller;

import com.pas.planosvoo.application.dto.DisponibilidadeAeroportoOutput;
import com.pas.planosvoo.application.dto.DisponibilidadeAeroviaOutput;
import com.pas.planosvoo.application.port.in.ConsultarDisponibilidadeUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/disponibilidade")
@Tag(name = "5. Disponibilidade", description = "Consulta de altitudes livres em aerovias e vagas livres em aeroportos")
public class DisponibilidadeController {

    private final ConsultarDisponibilidadeUseCase useCase;

    public DisponibilidadeController(ConsultarDisponibilidadeUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping("/aerovias/{aeroviaId}")
    @Operation(summary = "Consultar altitudes disponiveis em uma aerovia para o intervalo informado")
    public DisponibilidadeAeroviaOutput consultarAerovia(
            @Parameter(example = "R3")
            @PathVariable String aeroviaId,
            @Parameter(example = "2026-12-15T10:00:00")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @Parameter(example = "2026-12-15T11:00:00")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        return useCase.consultarAerovia(aeroviaId, inicio, fim);
    }

    @GetMapping("/aeroportos/{codigo}")
    @Operation(summary = "Consultar vagas de estacionamento disponiveis em um aeroporto para o intervalo informado")
    public DisponibilidadeAeroportoOutput consultarAeroporto(
            @Parameter(example = "POA")
            @PathVariable String codigo,
            @Parameter(example = "2026-12-15T11:00:00")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @Parameter(example = "2026-12-15T12:30:00")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        return useCase.consultarAeroporto(codigo, inicio, fim);
    }
}
