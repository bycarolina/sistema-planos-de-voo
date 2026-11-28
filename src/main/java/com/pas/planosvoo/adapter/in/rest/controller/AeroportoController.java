package com.pas.planosvoo.adapter.in.rest.controller;

import com.pas.planosvoo.adapter.in.rest.dto.AeroportoRequest;
import com.pas.planosvoo.adapter.in.rest.dto.AeroportoResponse;
import com.pas.planosvoo.application.port.in.GerenciarAeroportoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/aeroportos")
@Tag(name = "1. Aeroportos", description = "Consulta e cadastro de aeroportos da malha aérea")
public class AeroportoController {

    private final GerenciarAeroportoUseCase useCase;

    public AeroportoController(GerenciarAeroportoUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    @Operation(summary = "Listar todos os aeroportos cadastrados")
    public List<AeroportoResponse> listarTodos() {
        return useCase.listarTodos().stream().map(AeroportoResponse::from).toList();
    }

    @GetMapping("/{codigo}")
    @Operation(summary = "Consultar aeroporto por código")
    public AeroportoResponse buscarPorCodigo(@PathVariable String codigo) {
        return AeroportoResponse.from(useCase.buscarPorCodigo(codigo));
    }

    @PostMapping
    @Operation(summary = "Cadastrar novo aeroporto")
    public ResponseEntity<AeroportoResponse> cadastrar(@Valid @RequestBody AeroportoRequest request) {
        var criado = useCase.cadastrar(request.codigo(), request.nome(), request.totalVagas());
        return ResponseEntity.status(HttpStatus.CREATED).body(AeroportoResponse.from(criado));
    }
}
