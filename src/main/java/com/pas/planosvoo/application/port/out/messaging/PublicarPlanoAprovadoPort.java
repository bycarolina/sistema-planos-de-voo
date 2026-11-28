package com.pas.planosvoo.application.port.out.messaging;

import com.pas.planosvoo.domain.model.PlanoVoo;

public interface PublicarPlanoAprovadoPort {
    void publicar(PlanoVoo plano);
}
