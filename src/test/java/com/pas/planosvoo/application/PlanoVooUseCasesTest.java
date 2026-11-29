package com.pas.planosvoo.application;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import com.pas.planosvoo.application.port.out.persistence.PlanoVooPersistencePort;
import com.pas.planosvoo.application.port.out.persistence.ReservaAeroviaPersistencePort;
import com.pas.planosvoo.application.port.out.persistence.ReservaVagaPersistencePort;
import com.pas.planosvoo.application.usecase.AprovarPlanoVooService;
import com.pas.planosvoo.application.usecase.CancelarPlanoVooService;
import com.pas.planosvoo.domain.model.*;
import com.pas.planosvoo.domain.enums.SituacaoPlano;
import com.pas.planosvoo.domain.enums.TipoPassagem;
import com.pas.planosvoo.domain.exception.DominioException;
import com.pas.planosvoo.domain.service.AlocadorRecursosService;
import com.pas.planosvoo.domain.service.CalculadorSlotsService;
import com.pas.planosvoo.domain.service.ValidadorPlanoVooService;
import com.pas.planosvoo.domain.vo.Trecho;
import com.pas.planosvoo.application.port.out.messaging.PublicarPlanoAprovadoPort;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PlanoVooUseCasesTest {

    private PlanoVooPersistencePort planoPort;
    private ReservaAeroviaPersistencePort reservaAeroviaPort;
    private ReservaVagaPersistencePort reservaVagaPort;
    private PublicarPlanoAprovadoPort publicacaoPort;
    private AprovarPlanoVooService aprovarService;
    private CancelarPlanoVooService cancelarService;

    private PlanoVoo planoValido;

    @BeforeEach
    void setup() {
        planoPort = mock(PlanoVooPersistencePort.class);
        reservaAeroviaPort = mock(ReservaAeroviaPersistencePort.class);
        reservaVagaPort = mock(ReservaVagaPersistencePort.class);
        publicacaoPort = mock(PublicarPlanoAprovadoPort.class);

        CalculadorSlotsService calc = new CalculadorSlotsService();
        ValidadorPlanoVooService validador = new ValidadorPlanoVooService(calc);
        AlocadorRecursosService alocador = new AlocadorRecursosService(calc);

        aprovarService = new AprovarPlanoVooService(
                planoPort, validador, alocador, reservaAeroviaPort, reservaVagaPort, publicacaoPort);

        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneOffset.UTC);
        cancelarService = new CancelarPlanoVooService(
                planoPort, reservaAeroviaPort, reservaVagaPort, fixedClock);

        Aeroporto poa = new Aeroporto("POA", "Porto Alegre", 41);
        Aeroporto fln = new Aeroporto("FLN", "Florianopolis", 16);
        Aerovia r1 = new Aerovia("R1", poa, fln, 363);
        Piloto piloto = new Piloto("PIL-001", "Helena");
        Aeronave pax = new AeronaveComercialPassageiros("PR-PAX", 800, 3000, "VoeBrasil", 180);

        LocalDateTime partida = LocalDateTime.of(2026, 12, 15, 10, 0);
        LocalDateTime chegada = r1.calcularHorarioChegada(partida, 800);

        planoValido = new PlanoVoo(UUID.randomUUID(), "operador1", piloto, pax, poa, fln, partida);
        planoValido.definirPercurso(List.of(
                new Trecho(1, r1, 30000, partida, chegada, TipoPassagem.POUSO, 1, 30)
        ));

        when(planoPort.buscarPorId(planoValido.getId())).thenReturn(Optional.of(planoValido));
        when(planoPort.salvar(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void deveAprovarPlanoEEfetivarReservas() {
        when(reservaAeroviaPort.existeReserva(anyString(), anyInt(), any())).thenReturn(false);
        when(reservaVagaPort.existeReserva(anyString(), anyInt(), any())).thenReturn(false);

        PlanoVoo aprovado = aprovarService.executar("operador1", planoValido.getId());

        assertEquals(SituacaoPlano.APROVADO, aprovado.getSituacao());
        verify(reservaAeroviaPort, times(1)).salvarTodas(anyList());
        verify(reservaVagaPort, times(1)).salvarTodas(anyList());
        verify(publicacaoPort, times(1)).publicar(aprovado);
    }

    @Test
    void naoDeveEfetivarReservasParciaisQuandoHouverConflito() {
        when(reservaAeroviaPort.existeReserva(anyString(), anyInt(), any())).thenReturn(false);
        when(reservaVagaPort.existeReserva(anyString(), anyInt(), any())).thenReturn(true);

        assertThrows(DominioException.class, () -> aprovarService.executar("operador1", planoValido.getId()));
        assertEquals(SituacaoPlano.EM_EDICAO, planoValido.getSituacao());
        verify(reservaAeroviaPort, never()).salvarTodas(anyList());
        verify(reservaVagaPort, never()).salvarTodas(anyList());
        verifyNoInteractions(publicacaoPort);
    }

    @Test
    void deveCancelarPlanoAprovadoFuturoELiberarReservas() {
        planoValido.aprovar();

        PlanoVoo cancelado = cancelarService.executar("operador1", planoValido.getId());

        assertEquals(SituacaoPlano.CANCELADO, cancelado.getSituacao());
        verify(reservaAeroviaPort, times(1)).removerPorPlanoVooId(planoValido.getId());
        verify(reservaVagaPort, times(1)).removerPorPlanoVooId(planoValido.getId());
    }

    @Test
    void naoDeveAprovarPlanoDeOutroUsuario() {
        assertThrows(
                com.pas.planosvoo.domain.exception.AcessoNegadoException.class,
                () -> aprovarService.executar("operador2", planoValido.getId()));

        assertEquals(SituacaoPlano.EM_EDICAO, planoValido.getSituacao());

        verifyNoInteractions(reservaAeroviaPort, reservaVagaPort, publicacaoPort);
        verify(planoPort, never()).salvar(any());
    }

    @Test
    void naoDeveCancelarPlanoDeOutroUsuario() {
        planoValido.aprovar();

        assertThrows(
                com.pas.planosvoo.domain.exception.AcessoNegadoException.class,
                () -> cancelarService.executar("operador2", planoValido.getId()));

        assertEquals(SituacaoPlano.APROVADO, planoValido.getSituacao());

        verifyNoInteractions(reservaAeroviaPort, reservaVagaPort, publicacaoPort);
        verify(planoPort, never()).salvar(any());
    }

    @Test
    void devePermitirAcessoAoProprietario() {
        assertDoesNotThrow(
                () -> planoValido.garantirProprietario("operador1"));

        assertEquals("operador1", planoValido.getCriador());
    }
}
