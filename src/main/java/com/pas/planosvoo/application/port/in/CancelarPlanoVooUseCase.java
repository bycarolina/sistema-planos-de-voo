package com.pas.planosvoo.application.port.in;

import com.pas.planosvoo.domain.entities.PlanoVoo;
import java.util.UUID;

public interface CancelarPlanoVooUseCase {
    PlanoVoo executar(UUID planoId);
}
