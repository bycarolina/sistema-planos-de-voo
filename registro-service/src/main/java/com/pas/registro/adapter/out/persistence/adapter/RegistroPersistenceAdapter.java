package com.pas.registro.adapter.out.persistence.adapter;

import com.pas.registro.adapter.out.persistence.entity.RegistroPlanoVooJpaEntity;
import com.pas.registro.adapter.out.persistence.repository.SpringRegistroRepository;
import com.pas.registro.application.port.out.persistence.RegistroPersistencePort;
import com.pas.registro.domain.model.RegistroPlanoVoo;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class RegistroPersistenceAdapter
        implements RegistroPersistencePort {

    private final SpringRegistroRepository repository;

    public RegistroPersistenceAdapter(
            SpringRegistroRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean salvarSeNovo(RegistroPlanoVoo r) {
        return repository.inserirSeNovo(
                r.eventId(),
                r.planoId(),
                r.criador(),
                r.aprovadoEm(),
                r.registradoEm(),
                r.payload()) > 0;
    }

    @Override
    public List<RegistroPlanoVoo> listarPorCriador(String criador) {
        return repository.findByCriadorOrderByAprovadoEmDesc(criador)
                .stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<RegistroPlanoVoo> buscarPorCriadorEPlanoId(
            String criador, UUID planoId) {
        return repository.findByCriadorAndPlanoId(criador, planoId)
                .map(this::toDomain);
    }

    private RegistroPlanoVoo toDomain(RegistroPlanoVooJpaEntity e) {
        return new RegistroPlanoVoo(
                e.getEventId(),
                e.getPlanoId(),
                e.getCriador(),
                e.getAprovadoEm(),
                e.getRegistradoEm(),
                e.getPayload());
    }
}