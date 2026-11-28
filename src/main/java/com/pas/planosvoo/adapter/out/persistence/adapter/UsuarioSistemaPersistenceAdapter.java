package com.pas.planosvoo.adapter.out.persistence.adapter;

import com.pas.planosvoo.adapter.out.persistence.mapper.DominioPersistenceMapper;
import com.pas.planosvoo.adapter.out.persistence.repository.SpringUsuarioSistemaRepository;
import com.pas.planosvoo.application.port.out.persistence.UsuarioSistemaPersistencePort;
import com.pas.planosvoo.domain.model.UsuarioSistema;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class UsuarioSistemaPersistenceAdapter
        implements UsuarioSistemaPersistencePort {

    private final SpringUsuarioSistemaRepository jpaRepository;
    private final DominioPersistenceMapper mapper;

    public UsuarioSistemaPersistenceAdapter(
            SpringUsuarioSistemaRepository jpaRepository,
            DominioPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public UsuarioSistema salvar(UsuarioSistema usuario) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(usuario)));
    }

    @Override
    public Optional<UsuarioSistema> buscarPorUsername(String username) {
        return jpaRepository.findByUsername(username).map(mapper::toDomain);
    }

    @Override
    public boolean existePorUsername(String username) {
        return jpaRepository.existsByUsername(username);
    }
}
