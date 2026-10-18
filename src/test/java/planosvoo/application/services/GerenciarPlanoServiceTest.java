
package planosvoo.application.services;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import planosvoo.application.ports.out.PlanoDeVooRepositoryPort;
import planosvoo.domain.model.*;

class GerenciarPlanoServiceTest {

    private GerenciarPlanoService service;

    private Piloto piloto;
    private Aeronave aeronave;
    private Aeroporto poa;
    private Aeroporto fln;
    private LocalDateTime partida;

    @BeforeEach
    void configurar() {
        service = new GerenciarPlanoService(
            new RepositorioEmMemoria()
        );

        piloto = new Piloto(1L, "Ana Silva");

        aeronave = new AeronaveParticular(
            "PT-ABC", 300, 1000, "Oficina A"
        );

        poa = new Aeroporto("POA", "Porto Alegre", 41);
        fln = new Aeroporto("FLN", "Florianópolis", 16);

        partida = LocalDateTime.of(2026, 10, 20, 8, 0);
    }

    private PlanoDeVoo criarPlano() {
        return service.criar(
            1L, piloto, aeronave, poa, fln, partida
        );
    }

    @Test
    void deveCriarESalvarPlano() {
        PlanoDeVoo plano = criarPlano();

        assertEquals(1L, plano.getIdentificador());
        assertEquals(SituacaoPlano.EM_EDICAO, plano.getSituacao());

        assertEquals(
            1L,
            service.consultar(1L).getIdentificador()
        );
    }

    @Test
    void deveListarPlanosCriados() {
        criarPlano();

        service.criar(
            2L, piloto, aeronave, poa, fln,
            partida.plusHours(2)
        );

        assertEquals(2, service.listarTodos().size());
        assertEquals(2, service.listarEmEdicao().size());
    }

    @Test
    void deveEditarPlanoEmEdicao() {
        criarPlano();

        LocalDateTime novaPartida = partida.plusHours(1);

        PlanoDeVoo atualizado = service.editar(
            1L, piloto, aeronave, poa, fln, novaPartida
        );

        assertEquals(
            novaPartida,
            atualizado.getDataHoraPartida()
        );
    }

    @Test
    void deveDefinirPercurso() {
        criarPlano();

        Aerovia r1 = new Aerovia("R1", poa, fln, 363);

        Trecho trecho = new Trecho(
            r1, 25000, partida,
            TipoPassagem.POUSO,
            new Pouso(1, 30),
            aeronave
        );

        PlanoDeVoo atualizado = service.definirPercurso(
            1L, List.of(trecho)
        );

        assertEquals(1, atualizado.getTrechos().size());
    }

    @Test
    void deveAbandonarPlano() {
        criarPlano();

        PlanoDeVoo abandonado = service.abandonar(1L);

        assertEquals(
            SituacaoPlano.ABANDONADO,
            abandonado.getSituacao()
        );

        assertTrue(service.listarEmEdicao().isEmpty());
    }

    @Test
    void naoDeveEditarPlanoAbandonado() {
        criarPlano();
        service.abandonar(1L);

        assertThrows(IllegalStateException.class, () ->
            service.editar(
                1L, piloto, aeronave, poa, fln,
                partida.plusHours(1)
            )
        );
    }

    @Test
    void deveRejeitarPlanoInexistente() {
        assertThrows(IllegalArgumentException.class, () ->
            service.consultar(999L)
        );
    }

    private static class RepositorioEmMemoria
            implements PlanoDeVooRepositoryPort {

        private final Map<Long, PlanoDeVoo> planos =
            new HashMap<>();

        @Override
        public PlanoDeVoo salvar(PlanoDeVoo plano) {
            planos.put(plano.getIdentificador(), plano);
            return plano;
        }

        @Override
        public Optional<PlanoDeVoo> buscarPorId(
            Long identificador
        ) {
            return Optional.ofNullable(
                planos.get(identificador)
            );
        }

        @Override
        public List<PlanoDeVoo> listarTodos() {
            return new ArrayList<>(planos.values());
        }

        @Override
        public List<PlanoDeVoo> buscarPorSituacao(
            SituacaoPlano situacao
        ) {
            return planos.values().stream()
                .filter(plano ->
                    plano.getSituacao() == situacao
                )
                .toList();
        }
    }
}
