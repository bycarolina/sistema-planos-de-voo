package com.pas.planosvoo.application.port.in;

import com.pas.planosvoo.domain.service.ResultadoValidacao;
import java.util.UUID;

public interface ValidarPlanoVooUseCase {
    ResultadoValidacao executar(String username, UUID planoId);
}
