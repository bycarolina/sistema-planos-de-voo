package com.pas.cadastro.adapter.out.persistence.repository;

import com.pas.cadastro.adapter.out.persistence.entity.AeroportoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringAeroportoRepository extends JpaRepository<AeroportoJpaEntity, String> {
}
