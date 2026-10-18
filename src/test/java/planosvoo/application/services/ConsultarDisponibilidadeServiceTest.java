
package planosvoo.application.services;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import planosvoo.application.ports.out.ReservaAeroviaRepositoryPort;
import planosvoo.application.ports.out.ReservaVagaRepositoryPort;
import planosvoo.domain.model.*;
import planosvoo.domain.services.CalculoSlotsService;

class ConsultarDisponibilidadeServiceTest {

    private ConsultarDisponibilidadeService service;
    private RepositorioAeroviasEmMemoria aerovias;
    private RepositorioVagasEmMemoria vagas;

    private Aeroporto poa;
    private Aeroporto fln;
    private Aerovia r1;
    private Aeronave aeronave;

    private final LocalDateTime inicio =
        LocalDateTime.of(2026, 10, 20, 8, 15);

    @BeforeEach
    void configurar() {
        aerovias = new RepositorioAeroviasEmMemoria();
        vagas = new RepositorioVagasEmMemoria();

        service = new ConsultarDisponibilidadeService(
            aerovias,
            vagas,
            new CalculoSlotsService()
        );

        poa = new Aeroporto("POA", "Porto Alegre", 41);
        fln = new Aeroporto("FLN", "Florianópolis", 16);

        r1 = new Aerovia("R1", poa, fln, 363);

        aeronave = new AeronaveParticular(
            "PT-ABC", 300, 1000, "Oficina A"
        );
    }

    @Test
    void deveEncontrarAeroviaDisponivel() {
        assertTrue(service.aeroviaDisponivel(
            "R1",
            25000,
            inicio,
            inicio.plusMinutes(30)
        ));
    }

    @Test
    void deveDetectarConflitoNaMesmaAltitudeESlot() {
        aerovias.salvarTodas(List.of(
            new ReservaAerovia(
                1L,
                10L,
                r1,
                25000,
                LocalDateTime.of(2026, 10, 20, 8, 0)
            )
        ));

        assertFalse(service.aeroviaDisponivel(
            "R1",
            25000,
            inicio,
            inicio.plusMinutes(30)
        ));
    }

    @Test
    void devePermitirOutraAltitudeNoMesmoHorario() {
        aerovias.salvarTodas(List.of(
            new ReservaAerovia(
                1L,
                10L,
                r1,
                25000,
                LocalDateTime.of(2026, 10, 20, 8, 0)
            )
        ));

        assertTrue(service.aeroviaDisponivel(
            "R1",
            26000,
            inicio,
            inicio.plusMinutes(30)
        ));
    }

    @Test
    void deveDetectarConflitoEmHorarioParcial() {
        aerovias.salvarTodas(List.of(
            new ReservaAerovia(
                1L,
                10L,
                r1,
                25000,
                LocalDateTime.of(2026, 10, 20, 9, 0)
            )
        ));

        assertFalse(service.aeroviaDisponivel(
            "R1",
            25000,
            inicio,
            inicio.plusMinutes(60)
        ));
    }

    @Test
    void deveDetectarConflitoDeEstacionamento() {
        vagas.salvarTodas(List.of(
            new ReservaVaga(
                1L,
                10L,
                fln,
                3,
                LocalDateTime.of(2026, 10, 20, 9, 0)
            )
        ));

        assertFalse(service.vagaDisponivel(
            "FLN",
            3,
            LocalDateTime.of(2026, 10, 20, 9, 10),
            LocalDateTime.of(2026, 10, 20, 9, 40)
        ));

        assertTrue(service.vagaDisponivel(
            "FLN",
            4,
            LocalDateTime.of(2026, 10, 20, 9, 10),
            LocalDateTime.of(2026, 10, 20, 9, 40)
        ));
    }

    @Test
    void deveIdentificarConflitosDoPlanoCompleto() {
        PlanoDeVoo plano = new PlanoDeVoo(
            20L,
            new Piloto(1L, "Ana Silva"),
            aeronave,
            poa,
            fln,
            inicio
        );

        plano.adicionarTrecho(new Trecho(
            r1,
            25000,
            inicio,
            TipoPassagem.POUSO,
            new Pouso(3, 30),
            aeronave
        ));

        aerovias.salvarTodas(List.of(
            new ReservaAerovia(
                1L,
                10L,
                r1,
                25000,
                LocalDateTime.of(2026, 10, 20, 8, 0)
            )
        ));

        vagas.salvarTodas(List.of(
            new ReservaVaga(
                1L,
                10L,
                fln,
                3,
                LocalDateTime.of(2026, 10, 20, 9, 0)
            )
        ));

        List<String> conflitos = service.verificarConflitos(plano);

        assertEquals(2, conflitos.size());
    }

    private static class RepositorioAeroviasEmMemoria
            implements ReservaAeroviaRepositoryPort {

        private final List<ReservaAerovia> reservas =
            new ArrayList<>();

        @Override
        public boolean existeConflito(
            String identificadorAerovia,
            int altitude,
            LocalDateTime inicioSlot
        ) {
            return reservas.stream().anyMatch(reserva ->
                reserva.getAerovia().getIdentificador()
                    .equals(identificadorAerovia)
                && reserva.getAltitude() == altitude
                && reserva.getInicioSlot().equals(inicioSlot)
            );
        }

        @Override
        public List<ReservaAerovia> buscarPorPlano(Long id) {
            return reservas.stream()
                .filter(r -> r.getIdentificadorPlano().equals(id))
                .toList();
        }

        @Override
        public List<ReservaAerovia> buscarPorAeroviaEData(
            String id,
            LocalDateTime inicio,
            LocalDateTime fim
        ) {
            return reservas.stream()
                .filter(r ->
                    r.getAerovia().getIdentificador().equals(id)
                    && !r.getInicioSlot().isBefore(inicio)
                    && r.getInicioSlot().isBefore(fim)
                )
                .toList();
        }

        @Override
        public void salvarTodas(List<ReservaAerovia> novas) {
            reservas.addAll(novas);
        }

        @Override
        public void excluirPorPlano(Long id) {
            reservas.removeIf(r ->
                r.getIdentificadorPlano().equals(id)
            );
        }
    }

    private static class RepositorioVagasEmMemoria
            implements ReservaVagaRepositoryPort {

        private final List<ReservaVaga> reservas =
            new ArrayList<>();

        @Override
        public boolean existeConflito(
            String codigoAeroporto,
            int numeroVaga,
            LocalDateTime inicioSlot
        ) {
            return reservas.stream().anyMatch(reserva ->
                reserva.getAeroporto().getCodigo()
                    .equals(codigoAeroporto)
                && reserva.getNumeroVaga() == numeroVaga
                && reserva.getInicioSlot().equals(inicioSlot)
            );
        }

        @Override
        public List<ReservaVaga> buscarPorPlano(Long id) {
            return reservas.stream()
                .filter(r -> r.getIdentificadorPlano().equals(id))
                .toList();
        }

        @Override
        public List<ReservaVaga> buscarPorAeroportoEData(
            String codigo,
            LocalDateTime inicio,
            LocalDateTime fim
        ) {
            return reservas.stream()
                .filter(r ->
                    r.getAeroporto().getCodigo().equals(codigo)
                    && !r.getInicioSlot().isBefore(inicio)
                    && r.getInicioSlot().isBefore(fim)
                )
                .toList();
        }

        @Override
        public void salvarTodas(List<ReservaVaga> novas) {
            reservas.addAll(novas);
        }

        @Override
        public void excluirPorPlano(Long id) {
            reservas.removeIf(r ->
                r.getIdentificadorPlano().equals(id)
            );
        }
    }
}
