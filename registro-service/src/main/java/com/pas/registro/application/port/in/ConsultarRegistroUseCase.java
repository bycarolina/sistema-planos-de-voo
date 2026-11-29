package com.pas.registro.application.port.in;

import com.pas.registro.domain.model.RegistroPlanoVoo;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConsultarRegistroUseCase {

    List<RegistroPlanoVoo> listar(String criador);

    Optional<RegistroPlanoVoo> buscar(
            String criador, UUID planoId);
}