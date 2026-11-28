package com.pas.planosvoo.adapter.out.persistence.repository;

import com.pas.planosvoo.adapter.out.persistence.entity.PlanoVooJpaEntity;
import com.pas.planosvoo.domain.enums.SituacaoPlano;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringPlanoVooRepository extends JpaRepository<PlanoVooJpaEntity, UUID> {
    List<PlanoVooJpaEntity> findBySituacao(SituacaoPlano situacao);

    List<PlanoVooJpaEntity> findByCriador(String criador);
    List<PlanoVooJpaEntity> findByCriadorAndSituacao(String criador, SituacaoPlano situacao);
}
