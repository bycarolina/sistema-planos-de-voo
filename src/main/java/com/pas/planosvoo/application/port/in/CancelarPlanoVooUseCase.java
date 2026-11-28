package com.pas.planosvoo.application.port.in;

import com.pas.planosvoo.domain.model.PlanoVoo;
import java.util.UUID;

public interface CancelarPlanoVooUseCase {
    PlanoVoo executar(String username, UUID planoId);
}
