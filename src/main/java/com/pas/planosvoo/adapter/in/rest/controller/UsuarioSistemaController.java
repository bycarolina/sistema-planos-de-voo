package com.pas.planosvoo.adapter.in.rest.controller;

import com.pas.planosvoo.adapter.in.rest.dto.NovoUsuarioSistemaRequest;
import com.pas.planosvoo.adapter.in.rest.dto.UsuarioSistemaResponse;
import com.pas.planosvoo.application.port.in.GerenciarUsuarioSistemaUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios-sistema")
@Tag(name = "7. Usuarios do sistema", description = "Cadastro de usuarios")
public class UsuarioSistemaController {

    private final GerenciarUsuarioSistemaUseCase useCase;

    public UsuarioSistemaController(
            GerenciarUsuarioSistemaUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    @Operation(summary = "Cadastrar usuario do sistema")
    public ResponseEntity<UsuarioSistemaResponse> cadastrar(
            @Valid @RequestBody NovoUsuarioSistemaRequest request) {

        var criado = useCase.cadastrar(
                request.username(),
                request.senha(),
                request.perfil()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(UsuarioSistemaResponse.from(criado));
    }

    @GetMapping("/me")
    @Operation(summary = "Consultar usuario autenticado")
    public java.util.Map<String, String> consultarUsuarioAutenticado(
            org.springframework.security.core.Authentication authentication) {

        String perfil = authentication.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .filter(authority -> authority.startsWith("ROLE_"))
                .map(authority -> authority.substring(5))
                .findFirst()
                .orElseThrow();

        return java.util.Map.of(
                "username", authentication.getName(),
                "perfil", perfil
        );
    }
}
