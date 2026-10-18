package planosvoo.application.ports.out;

public interface TransacaoPlanoPort {

    void executar(Runnable operacao);
}