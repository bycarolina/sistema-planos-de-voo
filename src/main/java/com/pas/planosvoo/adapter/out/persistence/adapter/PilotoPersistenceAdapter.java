package com.pas.planosvoo.adapter.out.persistence.adapter;

import com.pas.planosvoo.adapter.out.persistence.mapper.DominioPersistenceMapper;
import com.pas.planosvoo.adapter.out.persistence.repository.SpringPilotoRepository;
import com.pas.planosvoo.application.port.out.persistence.PilotoPersistencePort;
import com.pas.planosvoo.domain.entities.Piloto;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class PilotoPersistenceAdapter implements PilotoPersistencePort {

    private final SpringPilotoRepository jpaRepository;
    private final DominioPersistenceMapper mapper;

    public PilotoPersistenceAdapter(SpringPilotoRepository jpaRepository, DominioPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Piloto salvar(Piloto piloto) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(piloto)));
    }

    @Override
    public Optional<Piloto> buscarPorIdentificador(String identificador) {
        return jpaRepository.findById(identificador).map(mapper::toDomain);
    }

    @Override
    public List<Piloto> listarTodos() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existePorIdentificador(String identificador) {
        return jpaRepository.existsById(identificador);
    }
}
