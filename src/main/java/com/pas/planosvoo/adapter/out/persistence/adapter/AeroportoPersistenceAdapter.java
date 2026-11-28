package com.pas.planosvoo.adapter.out.persistence.adapter;

import com.pas.planosvoo.adapter.out.persistence.mapper.DominioPersistenceMapper;
import com.pas.planosvoo.adapter.out.persistence.repository.SpringAeroportoRepository;
import com.pas.planosvoo.application.port.out.persistence.AeroportoPersistencePort;
import com.pas.planosvoo.domain.entities.Aeroporto;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class AeroportoPersistenceAdapter implements AeroportoPersistencePort {

    private final SpringAeroportoRepository jpaRepository;
    private final DominioPersistenceMapper mapper;

    public AeroportoPersistenceAdapter(SpringAeroportoRepository jpaRepository, DominioPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Aeroporto salvar(Aeroporto aeroporto) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(aeroporto)));
    }

    @Override
    public Optional<Aeroporto> buscarPorCodigo(String codigo) {
        return jpaRepository.findById(codigo).map(mapper::toDomain);
    }

    @Override
    public List<Aeroporto> listarTodos() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existePorCodigo(String codigo) {
        return jpaRepository.existsById(codigo);
    }
}
