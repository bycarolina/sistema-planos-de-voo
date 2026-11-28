package com.pas.planosvoo.adapter.out.persistence.adapter;

import com.pas.planosvoo.adapter.out.persistence.entity.ReservaVagaJpaEntity;
import com.pas.planosvoo.adapter.out.persistence.repository.SpringReservaVagaRepository;
import com.pas.planosvoo.application.port.out.persistence.ReservaVagaPersistencePort;
import com.pas.planosvoo.domain.entities.ReservaVaga;
import com.pas.planosvoo.domain.vo.SlotHorario;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class ReservaVagaPersistenceAdapter implements ReservaVagaPersistencePort {

    private final SpringReservaVagaRepository jpaRepository;

    public ReservaVagaPersistenceAdapter(SpringReservaVagaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public boolean existeReserva(String aeroportoCodigo, int numeroVaga, SlotHorario slot) {
        return jpaRepository.existsByAeroportoCodigoAndNumeroVagaAndDataSlotAndHoraSlot(
                aeroportoCodigo, numeroVaga, slot.data(), slot.horaInicio());
    }

    @Override
    public Set<Integer> buscarVagasOcupadas(String aeroportoCodigo, List<SlotHorario> slots) {
        Set<Integer> ocupadas = new HashSet<>();
        for (SlotHorario slot : slots) {
            jpaRepository.findByAeroportoCodigoAndDataSlotAndHoraSlot(aeroportoCodigo, slot.data(), slot.horaInicio())
                    .forEach(r -> ocupadas.add(r.getNumeroVaga()));
        }
        return ocupadas;
    }

    @Override
    public void salvarTodas(List<ReservaVaga> reservas) {
        List<ReservaVagaJpaEntity> entities = reservas.stream()
                .map(r -> new ReservaVagaJpaEntity(
                        r.getId(), r.getPlanoVooId(), r.getAeroportoCodigo(),
                        r.getNumeroVaga(), r.getSlot().data(), r.getSlot().horaInicio()))
                .toList();
        jpaRepository.saveAllAndFlush(entities);
    }

    @Override
    public void removerPorPlanoVooId(UUID planoVooId) {
        jpaRepository.deleteByPlanoVooId(planoVooId);
    }
}
