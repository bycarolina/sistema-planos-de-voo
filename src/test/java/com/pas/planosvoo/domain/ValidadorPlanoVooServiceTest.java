package com.pas.planosvoo.domain;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.pas.planosvoo.domain.model.*;
import com.pas.planosvoo.domain.enums.TipoPassagem;
import com.pas.planosvoo.domain.service.CalculadorSlotsService;
import com.pas.planosvoo.domain.service.ResultadoValidacao;
import com.pas.planosvoo.domain.service.ValidadorPlanoVooService;
import com.pas.planosvoo.domain.service.VerificadorDisponibilidadeRecursos;
import com.pas.planosvoo.domain.vo.Trecho;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ValidadorPlanoVooServiceTest {

    private VerificadorDisponibilidadeRecursos verificadorDisponibilidade;
    private ValidadorPlanoVooService validador;

    private Aeroporto poa;
    private Aeroporto fln;
    private Aeroporto gru;
    private Aerovia r1;
    private Aerovia r2;
    private Piloto piloto;

    @BeforeEach
    void setup() {
        verificadorDisponibilidade = mock(VerificadorDisponibilidadeRecursos.class);
        when(verificadorDisponibilidade.aeroviaOcupada(anyString(), anyInt(), any())).thenReturn(false);
        when(verificadorDisponibilidade.vagaOcupada(anyString(), anyInt(), any())).thenReturn(false);

        validador = new ValidadorPlanoVooService(new CalculadorSlotsService());

        poa = new Aeroporto("POA", "Porto Alegre", 41);
        fln = new Aeroporto("FLN", "Florianópolis", 16);
        gru = new Aeroporto("GRU", "Guarulhos", 115);
        r1 = new Aerovia("R1", poa, fln, 363);
        r2 = new Aerovia("R2", poa, gru, 865);
        piloto = new Piloto("PIL-1", "Teste");
    }

    @Test
    void deveValidarPlanoValidoComSucesso() {
        Aeronave pax = new AeronaveComercialPassageiros("PR-TEST", 800, 3000, "Companhia", 150);
        LocalDateTime partida = LocalDateTime.of(2026, 12, 15, 10, 0);
        LocalDateTime chegada = r1.calcularHorarioChegada(partida, 800);

        PlanoVoo plano = new PlanoVoo(null, "operador1", piloto, pax, poa, fln, partida);
        plano.definirPercurso(List.of(
                new Trecho(1, r1, 30000, partida, chegada, TipoPassagem.POUSO, 1, 30)
        ));

        ResultadoValidacao res = validador.validar(plano, verificadorDisponibilidade);
        assertTrue(res.valido(), () -> "Erros inesperados: " + res.erros());
    }

    @Test
    void deveRejeitarAutonomiaAcimaDe85PorCento() {
        Aeronave particular = new AeronaveParticular("PT-LOW", 500, 1000, "Manutencao");
        LocalDateTime partida = LocalDateTime.of(2026, 12, 15, 10, 0);
        LocalDateTime chegada = r2.calcularHorarioChegada(partida, 500);

        PlanoVoo plano = new PlanoVoo(null, "operador1", piloto, particular, poa, gru, partida);
        plano.definirPercurso(List.of(
                new Trecho(1, r2, 26000, partida, chegada, TipoPassagem.POUSO, 1, 30)
        ));

        ResultadoValidacao res = validador.validar(plano, verificadorDisponibilidade);
        assertFalse(res.valido());
        assertTrue(res.erros().stream().anyMatch(e -> e.contains("85%")));
    }

    @Test
    void deveRejeitarAeronaveCargaForaDaMadrugada() {
        Aeronave carga = new AeronaveComercialCarga("PR-CRG", 800, 3000, "Cargo", 40);
        LocalDateTime partidaTarde = LocalDateTime.of(2026, 12, 15, 5, 45);
        LocalDateTime chegadaTarde = r1.calcularHorarioChegada(partidaTarde, 800);

        PlanoVoo plano = new PlanoVoo(null, "operador1", piloto, carga, poa, fln, partidaTarde);
        plano.definirPercurso(List.of(
                new Trecho(1, r1, 29000, partidaTarde, chegadaTarde, TipoPassagem.POUSO, 1, 30)
        ));

        ResultadoValidacao res = validador.validar(plano, verificadorDisponibilidade);
        assertFalse(res.valido());
        assertTrue(res.erros().stream().anyMatch(e -> e.contains("06:00")));
    }
}
