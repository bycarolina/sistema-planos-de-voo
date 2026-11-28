package com.pas.planosvoo.adapter.out.persistence.adapter;

import com.pas.planosvoo.adapter.out.persistence.mapper.DominioPersistenceMapper;
import com.pas.planosvoo.adapter.out.persistence.repository.SpringPlanoVooRepository;
import com.pas.planosvoo.application.port.out.persistence.PlanoVooPersistencePort;
import com.pas.planosvoo.domain.model.PlanoVoo;
import com.pas.planosvoo.domain.enums.SituacaoPlano;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class PlanoVooPersistenceAdapter implements PlanoVooPersistencePort {

    private final SpringPlanoVooRepository jpaRepository;
    private final DominioPersistenceMapper mapper;

    public PlanoVooPersistenceAdapter(SpringPlanoVooRepository jpaRepository, DominioPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public PlanoVoo salvar(PlanoVoo planoVoo) {
        return mapper.toDomain(jpaRepository.saveAndFlush(mapper.toEntity(planoVoo)));
    }

    @Override
    public Optional<PlanoVoo> buscarPorId(UUID id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<PlanoVoo> listarTodos() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<PlanoVoo> listarPorSituacao(SituacaoPlano situacao) {
        return jpaRepository.findBySituacao(situacao).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<PlanoVoo> listarPorCriador(String criador) {
        return jpaRepository.findByCriador(criador)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<PlanoVoo> listarPorCriadorESituacao(
            String criador, SituacaoPlano situacao) {
        return jpaRepository.findByCriadorAndSituacao(criador, situacao)
                .stream().map(mapper::toDomain).toList();
    }

}
