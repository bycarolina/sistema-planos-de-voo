package com.pas.cadastro.adapter.in.rest.controller;

import com.pas.cadastro.adapter.in.rest.dto.AeroviaRequest;
import com.pas.cadastro.adapter.in.rest.dto.AeroviaResponse;
import com.pas.cadastro.application.port.in.GerenciarAeroviaUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/aerovias")
@Tag(name = "2. Aerovias", description = "Consulta e cadastro de aerovias orientadas (imutaveis apos criacao)")
public class AeroviaController {

    private final GerenciarAeroviaUseCase useCase;

    public AeroviaController(GerenciarAeroviaUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    @Operation(summary = "Listar todas as aerovias cadastradas")
    public List<AeroviaResponse> listarTodas(@RequestParam(required = false) String origem, @RequestParam(required = false) String destino) {
        return useCase.filtrar(origem, destino).stream().map(AeroviaResponse::from).toList();
    }

    @GetMapping("/{identificador}")
    @Operation(summary = "Consultar aerovia por identificador")
    public AeroviaResponse buscarPorIdentificador(@PathVariable String identificador) {
        return AeroviaResponse.from(useCase.buscarPorIdentificador(identificador));
    }

    @PostMapping
    @Operation(summary = "Cadastrar nova aerovia (nao pode ser alterada ou removida posteriormente)")
    public ResponseEntity<AeroviaResponse> cadastrar(@Valid @RequestBody AeroviaRequest request) {
        var criada = useCase.cadastrar(
                request.identificador(), request.origemCodigo(), request.destinoCodigo(), request.distanciaKm());
        return ResponseEntity.status(HttpStatus.CREATED).body(AeroviaResponse.from(criada));
    }
}
