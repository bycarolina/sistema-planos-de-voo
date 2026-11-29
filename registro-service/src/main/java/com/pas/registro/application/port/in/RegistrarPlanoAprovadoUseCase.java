package com.pas.registro.application.port.in;

import com.pas.registro.domain.model.RegistroPlanoVoo;

public interface RegistrarPlanoAprovadoUseCase {
    void executar(RegistroPlanoVoo registro);
}