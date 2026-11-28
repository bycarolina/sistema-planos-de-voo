package com.pas.planosvoo.application.port.out.persistence;

import com.pas.planosvoo.domain.entities.ReservaAerovia;
import com.pas.planosvoo.domain.vo.SlotHorario;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface ReservaAeroviaPersistencePort {
    boolean existeReserva(String aeroviaId, int altitudePes, SlotHorario slot);
    Set<Integer> buscarAltitudesOcupadas(String aeroviaId, List<SlotHorario> slots);
    void salvarTodas(List<ReservaAerovia> reservas);
    void removerPorPlanoVooId(UUID planoVooId);
}
