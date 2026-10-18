
package planosvoo.application.ports.out;

import java.util.List;
import java.util.Optional;

import planosvoo.domain.model.Aerovia;

public interface AeroviaRepositoryPort {

    Optional<Aerovia> buscarPorIdentificador(String identificador);

    List<Aerovia> listarTodas();

    Aerovia salvar(Aerovia aerovia);
}
