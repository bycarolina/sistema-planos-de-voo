
package planosvoo.application.services;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import planosvoo.application.ports.out.PlanoDeVooRepositoryPort;
import planosvoo.domain.model.*;
import planosvoo.domain.services.ValidacaoOperacionalService;
import planosvoo.domain.services.ValidacaoPercursoService;

class ValidarPlanoServiceTest {

    private ValidarPlanoService service;
    private PlanoDeVoo plano;
    private Aeronave aeronave;
    private Aeroporto poa;
    private Aeroporto fln;
    private LocalDateTime partida;

    @BeforeEach
    void configurar() {
        poa = new Aeroporto("POA", "Porto Alegre", 41);
        fln = new Aeroporto("FLN", "Florianópolis", 16);

        aeronave = new AeronaveParticular(
            "PT-ABC", 300, 1000, "Oficina A"
        );

        partida = LocalDateTime.of(2026, 10, 20, 8, 0);

        plano = new PlanoDeVoo(
            1L,
            new Piloto(1L, "Ana Silva"),
            aeronave,
            poa,
            fln,
            partida
        );

        service = new ValidarPlanoService(
            new RepositorioDeTeste(plano),
            new ValidacaoPercursoService(),
            new ValidacaoOperacionalService()
        );
    }

    private void adicionarTrechoValido() {
        Aerovia r1 = new Aerovia("R1", poa, fln, 363);

        plano.adicionarTrecho(new Trecho(
            r1,
            25000,
            partida,
            TipoPassagem.POUSO,
            new Pouso(1, 30),
            aeronave
        ));
    }

    @Test
    void deveValidarPlanoCorreto() {
        adicionarTrechoValido();

        List<String> erros = service.validar(1L);

        assertTrue(erros.isEmpty());
    }

    @Test
    void deveIdentificarPlanoSemTrechos() {
        List<String> erros = service.validar(1L);

        assertFalse(erros.isEmpty());
    }

    @Test
    void deveIdentificarAltitudeInvalida() {
        Aerovia r1 = new Aerovia("R1", poa, fln, 363);

        plano.adicionarTrecho(new Trecho(
            r1,
            28000,
            partida,
            TipoPassagem.POUSO,
            new Pouso(1, 30),
            aeronave
        ));

        List<String> erros = service.validar(plano);

        assertFalse(erros.isEmpty());
    }

    @Test
    void deveRejeitarPlanoInexistente() {
        assertThrows(IllegalArgumentException.class, () ->
            service.validar(999L)
        );
    }

    private static class RepositorioDeTeste
            implements PlanoDeVooRepositoryPort {

        private final PlanoDeVoo plano;

        RepositorioDeTeste(PlanoDeVoo plano) {
            this.plano = plano;
        }

        @Override
        public PlanoDeVoo salvar(PlanoDeVoo novoPlano) {
            return novoPlano;
        }

        @Override
        public Optional<PlanoDeVoo> buscarPorId(Long id) {
            if (plano.getIdentificador().equals(id)) {
                return Optional.of(plano);
            }

            return Optional.empty();
        }

        @Override
        public List<PlanoDeVoo> listarTodos() {
            return List.of(plano);
        }

        @Override
        public List<PlanoDeVoo> buscarPorSituacao(
            SituacaoPlano situacao
        ) {
            if (plano.getSituacao() == situacao) {
                return List.of(plano);
            }

            return List.of();
        }
    }
}
