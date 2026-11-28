package com.pas.planosvoo.application.port.out.persistence;

import com.pas.planosvoo.domain.entities.ReservaVaga;
import com.pas.planosvoo.domain.vo.SlotHorario;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface ReservaVagaPersistencePort {
    boolean existeReserva(String aeroportoCodigo, int numeroVaga, SlotHorario slot);
    Set<Integer> buscarVagasOcupadas(String aeroportoCodigo, List<SlotHorario> slots);
    void salvarTodas(List<ReservaVaga> reservas);
    void removerPorPlanoVooId(UUID planoVooId);
}
