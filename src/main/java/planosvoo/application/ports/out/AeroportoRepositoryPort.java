
package planosvoo.application.ports.out;

import java.util.List;
import java.util.Optional;

import planosvoo.domain.model.Aeroporto;

public interface AeroportoRepositoryPort {

    Optional<Aeroporto> buscarPorCodigo(String codigo);

    List<Aeroporto> listarTodos();

    Aeroporto salvar(Aeroporto aeroporto);
}
