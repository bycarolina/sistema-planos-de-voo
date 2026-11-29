package com.pas.registro.application.port.out.persistence;

import com.pas.registro.domain.model.RegistroPlanoVoo;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RegistroPersistencePort {

    boolean salvarSeNovo(RegistroPlanoVoo registro);

    List<RegistroPlanoVoo> listarPorCriador(String criador);

    Optional<RegistroPlanoVoo> buscarPorCriadorEPlanoId(
            String criador, UUID planoId);
}