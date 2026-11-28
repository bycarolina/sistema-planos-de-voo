package com.pas.planosvoo.adapter.in.rest.controller;

import com.pas.planosvoo.adapter.in.rest.dto.AeronaveRequest;
import com.pas.planosvoo.adapter.in.rest.dto.AeronaveResponse;
import com.pas.planosvoo.application.dto.CadastrarAeronaveCommand;
import com.pas.planosvoo.application.port.in.GerenciarAeronaveUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/aeronaves")
@Tag(name = "4. Aeronaves", description = "Consulta e cadastro de aeronaves por categoria")
public class AeronaveController {

    private final GerenciarAeronaveUseCase useCase;

    public AeronaveController(GerenciarAeronaveUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    @Operation(summary = "Listar todas as aeronaves")
    public List<AeronaveResponse> listarTodas() {
        return useCase.listarTodas().stream().map(AeronaveResponse::from).toList();
    }

    @GetMapping("/{prefixo}")
    @Operation(summary = "Consultar aeronave por prefixo")
    public AeronaveResponse buscarPorPrefixo(@PathVariable String prefixo) {
        return AeronaveResponse.from(useCase.buscarPorPrefixo(prefixo));
    }

    @PostMapping
    @Operation(summary = "Cadastrar nova aeronave (PARTICULAR, COMERCIAL_PASSAGEIROS ou COMERCIAL_CARGA)")
    public ResponseEntity<AeronaveResponse> cadastrar(@Valid @RequestBody AeronaveRequest req) {
        CadastrarAeronaveCommand command = new CadastrarAeronaveCommand(
                req.prefixo(),
                req.categoria(),
                req.velocidadeCruzeiroKmh(),
                req.autonomiaNominalKm(),
                req.empresaManutencao(),
                req.companhiaAerea(),
                req.capacidadePassageiros(),
                req.capacidadeCargaToneladas()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(AeronaveResponse.from(useCase.cadastrar(command)));
    }
}
