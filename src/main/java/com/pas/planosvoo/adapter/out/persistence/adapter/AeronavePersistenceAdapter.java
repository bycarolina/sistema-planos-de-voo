package com.pas.planosvoo.adapter.out.persistence.adapter;

import com.pas.planosvoo.adapter.out.persistence.mapper.DominioPersistenceMapper;
import com.pas.planosvoo.adapter.out.persistence.repository.SpringAeronaveRepository;
import com.pas.planosvoo.application.port.out.persistence.AeronavePersistencePort;
import com.pas.planosvoo.domain.entities.Aeronave;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class AeronavePersistenceAdapter implements AeronavePersistencePort {

    private final SpringAeronaveRepository jpaRepository;
    private final DominioPersistenceMapper mapper;

    public AeronavePersistenceAdapter(SpringAeronaveRepository jpaRepository, DominioPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Aeronave salvar(Aeronave aeronave) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(aeronave)));
    }

    @Override
    public Optional<Aeronave> buscarPorPrefixo(String prefixo) {
        return jpaRepository.findById(prefixo).map(mapper::toDomain);
    }

    @Override
    public List<Aeronave> listarTodas() {
        return jpaRepository.findAll().stream().map(mapper::toDomain).toList();
    }

    @Override
    public boolean existePorPrefixo(String prefixo) {
        return jpaRepository.existsById(prefixo);
    }
}
