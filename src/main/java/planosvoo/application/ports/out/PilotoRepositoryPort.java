
package planosvoo.application.ports.out;

import java.util.List;
import java.util.Optional;

import planosvoo.domain.model.Piloto;

public interface PilotoRepositoryPort {

    Optional<Piloto> buscarPorId(Long identificador);

    List<Piloto> listarTodos();

    Piloto salvar(Piloto piloto);
}
