
package planosvoo.application.ports.out;

import java.util.List;
import java.util.Optional;

import planosvoo.domain.model.Aeronave;

public interface AeronaveRepositoryPort {

    Optional<Aeronave> buscarPorPrefixo(String prefixo);

    List<Aeronave> listarTodas();

    Aeronave salvar(Aeronave aeronave);
}
