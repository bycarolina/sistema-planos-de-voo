package com.pas.planosvoo.adapter.out.persistence.repository;

import com.pas.planosvoo.adapter.out.persistence.entity.AeroviaJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringAeroviaRepository extends JpaRepository<AeroviaJpaEntity, String> {
}
