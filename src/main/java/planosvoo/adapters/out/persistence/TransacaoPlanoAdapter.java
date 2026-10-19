
package planosvoo.adapters.out.persistence;

import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import planosvoo.application.ports.out.TransacaoPlanoPort;

@Component
public class TransacaoPlanoAdapter implements TransacaoPlanoPort {

    private final TransactionTemplate transacao;

    public TransacaoPlanoAdapter(
        PlatformTransactionManager gerenciador
    ) {
        this.transacao = new TransactionTemplate(gerenciador);
    }

    @Override
    public void executar(Runnable operacao) {
        transacao.executeWithoutResult(status -> operacao.run());
    }
}
