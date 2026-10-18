
package planosvoo.application.ports.out;

import java.time.LocalDateTime;
import java.util.List;

import planosvoo.domain.model.ReservaAerovia;

public interface ReservaAeroviaRepositoryPort {

    boolean existeConflito(
        String identificadorAerovia,
        int altitude,
        LocalDateTime inicioSlot
    );

    List<ReservaAerovia> buscarPorPlano(Long identificadorPlano);

    List<ReservaAerovia> buscarPorAeroviaEData(
        String identificadorAerovia,
        LocalDateTime inicio,
        LocalDateTime fim
    );

    void salvarTodas(List<ReservaAerovia> reservas);

    void excluirPorPlano(Long identificadorPlano);
}
