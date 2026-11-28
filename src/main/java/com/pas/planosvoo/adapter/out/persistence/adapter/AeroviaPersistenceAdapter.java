package com.pas.planosvoo.adapter.out.persistence.adapter;

import com.pas.planosvoo.adapter.out.persistence.mapper.DominioPersistenceMapper;
import com.pas.planosvoo.adapter.out.persistence.repository.SpringAeroviaRepository;
import com.pas.planosvoo.application.port.out.persistence.AeroviaPersistencePort;
import com.pas.planosvoo.domain.entities.Aerovia;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class AeroviaPersistenceAdapter implements AeroviaPersistencePort {

    private final SpringAeroviaRepository jpaRepository;
    private final DominioPersistenceMapper mapper;

    public AeroviaPersistenceAdapter(SpringAeroviaRepository jpaRepository, DominioPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Aerovia salvar(Aerovia aerovia) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(aerovia)));
    }

    @Override
    public Optional<Aerovia> buscarPorIdentificador(String identificador) {
        return jpaRepository.findById(identificador).map(mapper::toDomain);
    }

    @Override
    public List<Aerovia> listarTodas() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existePorIdentificador(String identificador) {
        return jpaRepository.existsById(identificador);
    }
}
