package com.pas.registro.application.usecase;

import com.pas.registro.application.port.in.RegistrarPlanoAprovadoUseCase;
import com.pas.registro.application.port.out.persistence.RegistroPersistencePort;
import com.pas.registro.domain.model.RegistroPlanoVoo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrarPlanoAprovadoService
        implements RegistrarPlanoAprovadoUseCase {

    private static final Logger log =
            LoggerFactory.getLogger(RegistrarPlanoAprovadoService.class);

    private final RegistroPersistencePort port;

    public RegistrarPlanoAprovadoService(RegistroPersistencePort port) {
        this.port = port;
    }

    @Override
    @Transactional
    public void executar(RegistroPlanoVoo registro) {

        if (port.salvarSeNovo(registro)) {
            log.info("EVENT_REGISTERED eventId={} planoId={}",
                    registro.eventId(), registro.planoId());
        } else {
            log.info("DUPLICATE_IGNORED eventId={}",
                    registro.eventId());
        }
    }
}