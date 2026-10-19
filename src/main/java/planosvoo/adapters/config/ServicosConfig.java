
package planosvoo.adapters.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import planosvoo.application.ports.out.*;
import planosvoo.application.services.*;
import planosvoo.domain.services.*;

@Configuration
public class ServicosConfig {

    @Bean
    public CalculoSlotsService calculoSlotsService() {
        return new CalculoSlotsService();
    }

    @Bean
    public ValidacaoPercursoService validacaoPercursoService() {
        return new ValidacaoPercursoService();
    }

    @Bean
    public ValidacaoOperacionalService validacaoOperacionalService() {
        return new ValidacaoOperacionalService();
    }

    @Bean
    public GerenciarPlanoService gerenciarPlanoService(
        PlanoDeVooRepositoryPort planos
    ) {
        return new GerenciarPlanoService(planos);
    }

    @Bean
    public ValidarPlanoService validarPlanoService(
        PlanoDeVooRepositoryPort planos,
        ValidacaoPercursoService percurso,
        ValidacaoOperacionalService operacional
    ) {
        return new ValidarPlanoService(
            planos, percurso, operacional
        );
    }

    @Bean
    public ConsultarDisponibilidadeService disponibilidadeService(
        ReservaAeroviaRepositoryPort reservasAerovias,
        ReservaVagaRepositoryPort reservasVagas,
        CalculoSlotsService slots
    ) {
        return new ConsultarDisponibilidadeService(
            reservasAerovias, reservasVagas, slots
        );
    }

    @Bean
    public GerarReservasService gerarReservasService(
        CalculoSlotsService slots
    ) {
        return new GerarReservasService(slots);
    }

    @Bean
    public AprovarPlanoService aprovarPlanoService(
        PlanoDeVooRepositoryPort planos,
        ReservaAeroviaRepositoryPort reservasAerovias,
        ReservaVagaRepositoryPort reservasVagas,
        ValidarPlanoService validacao,
        ConsultarDisponibilidadeService disponibilidade,
        GerarReservasService gerador,
        TransacaoPlanoPort transacao
    ) {
        return new AprovarPlanoService(
            planos,
            reservasAerovias,
            reservasVagas,
            validacao,
            disponibilidade,
            gerador,
            transacao
        );
    }

    @Bean
    public CancelarPlanoService cancelarPlanoService(
        PlanoDeVooRepositoryPort planos,
        ReservaAeroviaRepositoryPort reservasAerovias,
        ReservaVagaRepositoryPort reservasVagas,
        TransacaoPlanoPort transacao
    ) {
        return new CancelarPlanoService(
            planos, reservasAerovias, reservasVagas, transacao
        );
    }
}
