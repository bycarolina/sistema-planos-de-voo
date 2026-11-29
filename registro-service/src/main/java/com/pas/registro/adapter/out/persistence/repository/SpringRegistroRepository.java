package com.pas.registro.adapter.out.persistence.repository;

import com.pas.registro.adapter.out.persistence.entity.RegistroPlanoVooJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringRegistroRepository
        extends JpaRepository<RegistroPlanoVooJpaEntity, UUID> {

    List<RegistroPlanoVooJpaEntity>
        findByCriadorOrderByAprovadoEmDesc(String criador);

    Optional<RegistroPlanoVooJpaEntity>
        findByCriadorAndPlanoId(String criador, UUID planoId);

    @Modifying
    @Query(value = """
        INSERT INTO registros_planos_voo
        (event_id, plano_id, criador, aprovado_em, registrado_em, payload)
        VALUES
        (:eventId, :planoId, :criador, :aprovadoEm, :registradoEm, :payload)
        ON CONFLICT (event_id) DO NOTHING
        """, nativeQuery = true)
    int inserirSeNovo(
        @Param("eventId") UUID eventId,
        @Param("planoId") UUID planoId,
        @Param("criador") String criador,
        @Param("aprovadoEm") Instant aprovadoEm,
        @Param("registradoEm") Instant registradoEm,
        @Param("payload") String payload);
}