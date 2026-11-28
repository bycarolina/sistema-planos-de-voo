package com.pas.planosvoo.adapter.out.persistence.repository;

import com.pas.planosvoo.adapter.out.persistence.entity.AeronaveJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringAeronaveRepository extends JpaRepository<AeronaveJpaEntity, String> {
}
