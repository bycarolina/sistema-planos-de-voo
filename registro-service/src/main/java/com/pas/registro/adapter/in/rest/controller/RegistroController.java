package com.pas.registro.adapter.in.rest.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pas.registro.application.port.in.ConsultarRegistroUseCase;
import com.pas.registro.domain.model.RegistroPlanoVoo;
import java.security.Principal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/registros")
public class RegistroController {

    private final ConsultarRegistroUseCase useCase;
    private final ObjectMapper mapper;

    public RegistroController(
            ConsultarRegistroUseCase useCase,
            ObjectMapper mapper) {
        this.useCase = useCase;
        this.mapper = mapper;
    }

    @GetMapping
    public List<JsonNode> listar(Principal principal) {
        return useCase.listar(principal.getName())
                .stream().map(this::toJson).toList();
    }

    @GetMapping("/{planoId}")
    public ResponseEntity<JsonNode> buscar(
            Principal principal,
            @PathVariable UUID planoId) {

        return useCase.buscar(principal.getName(), planoId)
                .map(this::toJson)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private JsonNode toJson(RegistroPlanoVoo registro) {
        try {
            return mapper.readTree(registro.payload());
        } catch (Exception ex) {
            throw new IllegalStateException(
                    "Falha na leitura do registro", ex);
        }
    }
}