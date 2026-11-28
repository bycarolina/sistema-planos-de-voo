package com.pas.planosvoo.adapter.in.rest.controller;

import com.pas.planosvoo.adapter.in.rest.dto.PilotoRequest;
import com.pas.planosvoo.adapter.in.rest.dto.PilotoResponse;
import com.pas.planosvoo.application.port.in.GerenciarPilotoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pilotos")
@Tag(name = "3. Pilotos", description = "Consulta e cadastro de pilotos")
public class PilotoController {

    private final GerenciarPilotoUseCase useCase;

    public PilotoController(GerenciarPilotoUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    @Operation(summary = "Listar todos os pilotos")
    public List<PilotoResponse> listarTodos() {
        return useCase.listarTodos().stream().map(PilotoResponse::from).toList();
    }

    @GetMapping("/{identificador}")
    @Operation(summary = "Consultar piloto por identificador")
    public PilotoResponse buscarPorIdentificador(@PathVariable String identificador) {
        return PilotoResponse.from(useCase.buscarPorIdentificador(identificador));
    }

    @PostMapping
    @Operation(summary = "Cadastrar novo piloto")
    public ResponseEntity<PilotoResponse> cadastrar(@Valid @RequestBody PilotoRequest request) {
        var criado = useCase.cadastrar(request.identificador(), request.nome());
        return ResponseEntity.status(HttpStatus.CREATED).body(PilotoResponse.from(criado));
    }
}
