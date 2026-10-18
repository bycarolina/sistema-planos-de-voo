
package planosvoo.application.ports.out;

import java.time.LocalDateTime;
import java.util.List;

import planosvoo.domain.model.ReservaVaga;

public interface ReservaVagaRepositoryPort {

    boolean existeConflito(
        String codigoAeroporto,
        int numeroVaga,
        LocalDateTime inicioSlot
    );

    List<ReservaVaga> buscarPorPlano(Long identificadorPlano);

    List<ReservaVaga> buscarPorAeroportoEData(
        String codigoAeroporto,
        LocalDateTime inicio,
        LocalDateTime fim
    );

    void salvarTodas(List<ReservaVaga> reservas);

    void excluirPorPlano(Long identificadorPlano);
}
