package com.pas.planosvoo.adapter.out.http;

import com.pas.planosvoo.adapter.out.http.dto.AeroportoResponse;
import com.pas.planosvoo.adapter.out.http.dto.AeroviaResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

import java.util.List;

@HttpExchange(accept = "application/json")
public interface CadastroProxy {

    @GetExchange("/api/aeroportos")
    List<AeroportoResponse> listarAeroportos();

    @GetExchange("/api/aeroportos/{codigo}")
    AeroportoResponse buscarAeroporto(
            @PathVariable("codigo") String codigo);

    @GetExchange("/api/aerovias")
    List<AeroviaResponse> listarAerovias();

    @GetExchange("/api/aerovias/{identificador}")
    AeroviaResponse buscarAerovia(
            @PathVariable("identificador") String identificador);
}