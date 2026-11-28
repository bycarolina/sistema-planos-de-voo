package com.pas.planosvoo.adapter.out.persistence.repository;

import com.pas.planosvoo.adapter.out.persistence.entity.UsuarioSistemaJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SpringUsuarioSistemaRepository
        extends JpaRepository<UsuarioSistemaJpaEntity, Long> {

    Optional<UsuarioSistemaJpaEntity> findByUsername(String username);

    boolean existsByUsername(String username);
}
