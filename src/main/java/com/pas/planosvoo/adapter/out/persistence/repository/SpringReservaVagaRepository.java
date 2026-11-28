package com.pas.planosvoo.adapter.out.persistence.repository;

import com.pas.planosvoo.adapter.out.persistence.entity.ReservaVagaJpaEntity;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringReservaVagaRepository extends JpaRepository<ReservaVagaJpaEntity, UUID> {
    boolean existsByAeroportoCodigoAndNumeroVagaAndDataSlotAndHoraSlot(
            String aeroportoCodigo, int numeroVaga, LocalDate dataSlot, int horaSlot);

    List<ReservaVagaJpaEntity> findByAeroportoCodigoAndDataSlotAndHoraSlot(
            String aeroportoCodigo, LocalDate dataSlot, int horaSlot);

    void deleteByPlanoVooId(UUID planoVooId);
}
