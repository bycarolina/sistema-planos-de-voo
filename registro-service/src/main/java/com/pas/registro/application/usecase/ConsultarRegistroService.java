package com.pas.registro.application.usecase;

import com.pas.registro.application.port.in.ConsultarRegistroUseCase;
import com.pas.registro.application.port.out.persistence.RegistroPersistencePort;
import com.pas.registro.domain.model.RegistroPlanoVoo;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ConsultarRegistroService
        implements ConsultarRegistroUseCase {

    private final RegistroPersistencePort port;

    public ConsultarRegistroService(RegistroPersistencePort port) {
        this.port = port;
    }

    @Override
    public List<RegistroPlanoVoo> listar(String criador) {
        return port.listarPorCriador(criador);
    }

    @Override
    public Optional<RegistroPlanoVoo> buscar(
            String criador, UUID planoId) {
        return port.buscarPorCriadorEPlanoId(criador, planoId);
    }
}