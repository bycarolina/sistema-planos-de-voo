
package planosvoo.application.ports.out;

import java.util.List;
import java.util.Optional;

import planosvoo.domain.model.PlanoDeVoo;
import planosvoo.domain.model.SituacaoPlano;

public interface PlanoDeVooRepositoryPort {

    PlanoDeVoo salvar(PlanoDeVoo plano);

    Optional<PlanoDeVoo> buscarPorId(Long identificador);

    List<PlanoDeVoo> listarTodos();

    List<PlanoDeVoo> buscarPorSituacao(SituacaoPlano situacao);
}
