package com.pas.cadastro.adapter.out.http;

import com.pas.cadastro.adapter.out.http.dto.UsuarioAutenticadoResponse;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange(accept = "application/json")
public interface GestaoAuthProxy {

    @GetExchange("/api/usuarios-sistema/me")
    UsuarioAutenticadoResponse autenticar(
            @RequestHeader("Authorization") String authorization);
}