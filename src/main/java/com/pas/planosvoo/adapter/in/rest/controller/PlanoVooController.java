package com.pas.planosvoo.adapter.in.rest.controller;

import com.pas.planosvoo.adapter.in.rest.dto.*;
import com.pas.planosvoo.application.dto.TrechoInput;
import com.pas.planosvoo.application.port.in.*;
import com.pas.planosvoo.domain.enums.SituacaoPlano;
import com.pas.planosvoo.domain.service.ResultadoValidacao;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/planos-voo")
@Tag(name = "6. Planos de Voo", description = "Ciclo completo de criação, edição, validação, aprovação, abandono e cancelamento")
public class PlanoVooController {

    private final CriarPlanoVooUseCase criarPlanoUseCase;
    private final DefinirPercursoUseCase definirPercursoUseCase;
    private final ValidarPlanoVooUseCase validarPlanoUseCase;
    private final AprovarPlanoVooUseCase aprovarPlanoUseCase;
    private final AbandonarPlanoVooUseCase abandonarPlanoUseCase;
    private final CancelarPlanoVooUseCase cancelarPlanoUseCase;
    private final ConsultarPlanoVooUseCase consultarPlanoUseCase;

    public PlanoVooController(CriarPlanoVooUseCase criarPlanoUseCase,
                              DefinirPercursoUseCase definirPercursoUseCase,
                              ValidarPlanoVooUseCase validarPlanoUseCase,
                              AprovarPlanoVooUseCase aprovarPlanoUseCase,
                              AbandonarPlanoVooUseCase abandonarPlanoUseCase,
                              CancelarPlanoVooUseCase cancelarPlanoUseCase,
                              ConsultarPlanoVooUseCase consultarPlanoUseCase) {
        this.criarPlanoUseCase = criarPlanoUseCase;
        this.definirPercursoUseCase = definirPercursoUseCase;
        this.validarPlanoUseCase = validarPlanoUseCase;
        this.aprovarPlanoUseCase = aprovarPlanoUseCase;
        this.abandonarPlanoUseCase = abandonarPlanoUseCase;
        this.cancelarPlanoUseCase = cancelarPlanoUseCase;
        this.consultarPlanoUseCase = consultarPlanoUseCase;
    }

    @PostMapping
    @Operation(summary = "Criar novo plano de voo (nasce EM_EDICAO)")
    public ResponseEntity<PlanoVooResponse> criar(Principal principal, @Valid @RequestBody CriarPlanoVooRequest req) {
        var plano = criarPlanoUseCase.executar(principal.getName(),
                req.pilotoId(), req.aeronavePrefixo(), req.origemCodigo(), req.destinoCodigo(), req.dataHoraPartida());
        return ResponseEntity.status(HttpStatus.CREATED).body(PlanoVooResponse.from(plano));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar dados básicos de um plano EM_EDICAO")
    public PlanoVooResponse atualizarDadosBasicos(Principal principal, @PathVariable UUID id, @Valid @RequestBody CriarPlanoVooRequest req) {
        var plano = criarPlanoUseCase.atualizarDadosBasicos(principal.getName(),
                id, req.pilotoId(), req.aeronavePrefixo(), req.origemCodigo(), req.destinoCodigo(), req.dataHoraPartida());
        return PlanoVooResponse.from(plano);
    }

    @PutMapping("/{id}/percurso")
    @Operation(summary = "Definir ou alterar a sequência ordenada de trechos de um plano EM_EDICAO")
    public PlanoVooResponse definirPercurso(Principal principal, @PathVariable UUID id, @Valid @RequestBody DefinirPercursoRequest req) {
        List<TrechoInput> inputs = req.trechos().stream()
                .map(t -> new TrechoInput(
                        t.aeroviaId(), t.altitudePes(), t.horarioEntrada(),
                        t.tipoPassagem(), t.vagaPretendida(), t.tempoPermanenciaMinutos()))
                .toList();
        return PlanoVooResponse.from(definirPercursoUseCase.executar(principal.getName(), id, inputs));
    }

    @GetMapping
    @Operation(summary = "Listar planos de voo (opcionalmente filtrando por situação)")
    public List<PlanoVooResponse> listar(Principal principal, @RequestParam(required = false) SituacaoPlano situacao) {
        return consultarPlanoUseCase.listar(principal.getName(), situacao).stream().map(PlanoVooResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar plano de voo por identificador")
    public PlanoVooResponse buscarPorId(Principal principal, @PathVariable UUID id) {
        return PlanoVooResponse.from(consultarPlanoUseCase.buscarPorId(principal.getName(), id));
    }

    @PostMapping("/{id}/validar")
    @Operation(summary = "Validar plano EM_EDICAO sem alterar estado nem reservar recursos")
    public ResultadoValidacao validar(Principal principal, @PathVariable UUID id) {
        return validarPlanoUseCase.executar(principal.getName(), id);
    }

    @PostMapping("/{id}/aprovar")
    @Operation(summary = "Validar e aprovar plano EM_EDICAO efetivando atomicamente todas as reservas")
    public PlanoVooResponse aprovar(Principal principal, @PathVariable UUID id) {
        return PlanoVooResponse.from(aprovarPlanoUseCase.executar(principal.getName(), id));
    }

    @PostMapping("/{id}/abandonar")
    @Operation(summary = "Abandonar plano EM_EDICAO")
    public PlanoVooResponse abandonar(Principal principal, @PathVariable UUID id) {
        return PlanoVooResponse.from(abandonarPlanoUseCase.executar(principal.getName(), id));
    }

    @PostMapping("/{id}/cancelar")
    @Operation(summary = "Cancelar plano APROVADO futuro e liberar suas reservas")
    public PlanoVooResponse cancelar(Principal principal, @PathVariable UUID id) {
        return PlanoVooResponse.from(cancelarPlanoUseCase.executar(principal.getName(), id));
    }
}
