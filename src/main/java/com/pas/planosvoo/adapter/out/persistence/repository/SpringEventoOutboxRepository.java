package com.pas.planosvoo.adapter.out.persistence.repository;

import com.pas.planosvoo.adapter.out.persistence.entity.EventoOutboxJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface SpringEventoOutboxRepository
        extends JpaRepository<EventoOutboxJpaEntity, UUID> {

    boolean existsByPlanoId(UUID planoId);

    List<EventoOutboxJpaEntity>
        findTop20ByPublicadoEmIsNullOrderByCriadoEmAsc();
}