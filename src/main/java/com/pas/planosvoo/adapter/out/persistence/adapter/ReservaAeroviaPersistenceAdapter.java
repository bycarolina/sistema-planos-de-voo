package com.pas.planosvoo.adapter.out.persistence.adapter;

import com.pas.planosvoo.adapter.out.persistence.entity.ReservaAeroviaJpaEntity;
import com.pas.planosvoo.adapter.out.persistence.repository.SpringReservaAeroviaRepository;
import com.pas.planosvoo.application.port.out.persistence.ReservaAeroviaPersistencePort;
import com.pas.planosvoo.domain.entities.ReservaAerovia;
import com.pas.planosvoo.domain.vo.SlotHorario;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Repository;

@Repository
public class ReservaAeroviaPersistenceAdapter implements ReservaAeroviaPersistencePort {

    private final SpringReservaAeroviaRepository jpaRepository;

    public ReservaAeroviaPersistenceAdapter(SpringReservaAeroviaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public boolean existeReserva(String aeroviaId, int altitudePes, SlotHorario slot) {
        return jpaRepository.existsByAeroviaIdAndAltitudePesAndDataSlotAndHoraSlot(
                aeroviaId, altitudePes, slot.data(), slot.horaInicio());
    }

    @Override
    public Set<Integer> buscarAltitudesOcupadas(String aeroviaId, List<SlotHorario> slots) {
        Set<Integer> ocupadas = new HashSet<>();
        for (SlotHorario slot : slots) {
            jpaRepository.findByAeroviaIdAndDataSlotAndHoraSlot(aeroviaId, slot.data(), slot.horaInicio())
                    .forEach(r -> ocupadas.add(r.getAltitudePes()));
        }
        return ocupadas;
    }

    @Override
    public void salvarTodas(List<ReservaAerovia> reservas) {
        List<ReservaAeroviaJpaEntity> entities = reservas.stream()
                .map(r -> new ReservaAeroviaJpaEntity(
                        r.getId(), r.getPlanoVooId(), r.getAeroviaId(),
                        r.getAltitudePes(), r.getSlot().data(), r.getSlot().horaInicio()))
                .toList();
        jpaRepository.saveAllAndFlush(entities);
    }

    @Override
    public void removerPorPlanoVooId(UUID planoVooId) {
        jpaRepository.deleteByPlanoVooId(planoVooId);
    }
}
