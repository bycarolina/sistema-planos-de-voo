package com.pas.planosvoo.adapter.out.messaging;

import com.pas.planosvoo.application.port.out.messaging.PublicarPlanoAprovadoPort;
import com.pas.planosvoo.domain.model.PlanoVoo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class PublicarPlanoAprovadoAdapter implements PublicarPlanoAprovadoPort {

    private static final Logger log =
            LoggerFactory.getLogger(PublicarPlanoAprovadoAdapter.class);

    @Override
    public void publicar(PlanoVoo plano) {
        log.info("Solicitacao de publicacao do plano: {}", plano.getId());
    }
}
