package com.pas.planosvoo.domain.service;

import com.pas.planosvoo.domain.entities.PlanoVoo;
import com.pas.planosvoo.domain.entities.ReservaAerovia;
import com.pas.planosvoo.domain.entities.ReservaVaga;
import com.pas.planosvoo.domain.enums.TipoPassagem;
import com.pas.planosvoo.domain.vo.SlotHorario;
import com.pas.planosvoo.domain.vo.Trecho;
import java.util.ArrayList;
import java.util.List;

public class AlocadorRecursosService {

    private final CalculadorSlotsService calculadorSlots;

    public AlocadorRecursosService(CalculadorSlotsService calculadorSlots) {
        this.calculadorSlots = calculadorSlots;
    }

    public record ReservasGeradas(List<ReservaAerovia> aerovias, List<ReservaVaga> vagas) {}

    public ReservasGeradas gerarReservas(PlanoVoo plano) {
        List<ReservaAerovia> reservasAerovia = new ArrayList<>();
        List<ReservaVaga> reservasVaga = new ArrayList<>();

        for (Trecho trecho : plano.getTrechos()) {
            List<SlotHorario> slotsAerovia = calculadorSlots.calcularSlots(
                    trecho.horarioEntrada(), trecho.horarioChegada());
            for (SlotHorario slot : slotsAerovia) {
                reservasAerovia.add(new ReservaAerovia(
                        null, plano.getId(), trecho.aerovia().getIdentificador(), trecho.altitudePes(), slot));
            }

            if (trecho.tipoPassagem() == TipoPassagem.POUSO) {
                List<SlotHorario> slotsVaga = calculadorSlots.calcularSlots(
                        trecho.horarioChegada(), trecho.horarioSaidaAeroportoDestino());
                for (SlotHorario slot : slotsVaga) {
                    reservasVaga.add(new ReservaVaga(
                            null, plano.getId(), trecho.aerovia().getDestino().getCodigo(), trecho.vagaPretendida(), slot));
                }
            }
        }
        return new ReservasGeradas(reservasAerovia, reservasVaga);
    }
}
