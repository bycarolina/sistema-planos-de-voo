
package planosvoo.application.services;

import java.util.ArrayList;
import java.util.List;

import planosvoo.application.ports.out.PlanoDeVooRepositoryPort;
import planosvoo.domain.model.PlanoDeVoo;
import planosvoo.domain.services.ValidacaoOperacionalService;
import planosvoo.domain.services.ValidacaoPercursoService;

public class ValidarPlanoService {

    private final PlanoDeVooRepositoryPort planoRepository;
    private final ValidacaoPercursoService validacaoPercurso;
    private final ValidacaoOperacionalService validacaoOperacional;

    public ValidarPlanoService(
        PlanoDeVooRepositoryPort planoRepository,
        ValidacaoPercursoService validacaoPercurso,
        ValidacaoOperacionalService validacaoOperacional
    ) {
        if (planoRepository == null
                || validacaoPercurso == null
                || validacaoOperacional == null) {
            throw new IllegalArgumentException(
                "As dependências de validação são obrigatórias."
            );
        }

        this.planoRepository = planoRepository;
        this.validacaoPercurso = validacaoPercurso;
        this.validacaoOperacional = validacaoOperacional;
    }

    public List<String> validar(Long identificadorPlano) {
        PlanoDeVoo plano = planoRepository
            .buscarPorId(identificadorPlano)
            .orElseThrow(() -> new IllegalArgumentException(
                "Plano de voo não encontrado: " + identificadorPlano
            ));

        return validar(plano);
    }

    public List<String> validar(PlanoDeVoo plano) {
        if (plano == null) {
            throw new IllegalArgumentException(
                "O plano de voo é obrigatório."
            );
        }

        List<String> erros = new ArrayList<>();

        erros.addAll(validacaoPercurso.validar(plano));
        erros.addAll(validacaoOperacional.validar(plano));

        return List.copyOf(erros);
    }
}