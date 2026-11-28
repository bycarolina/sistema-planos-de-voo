package com.pas.planosvoo.adapter.out.persistence.repository;

import com.pas.planosvoo.adapter.out.persistence.entity.PilotoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringPilotoRepository extends JpaRepository<PilotoJpaEntity, String> {
}
