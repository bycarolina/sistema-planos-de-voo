package com.pas.planosvoo.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

public record NovoUsuarioSistemaRequest(

        @NotBlank
        @Size(max = 100)
        String username,

        @NotBlank
        @Size(min = 8, max = 72)
        String senha,

        @Pattern(regexp = "(?i)ADMIN|OPERADOR")
        String perfil
) {}
