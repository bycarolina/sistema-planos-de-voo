package com.pas.cadastro.adapter.out.persistence.repository;

import com.pas.cadastro.adapter.out.persistence.entity.AeroviaJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringAeroviaRepository extends JpaRepository<AeroviaJpaEntity, String> {
}
