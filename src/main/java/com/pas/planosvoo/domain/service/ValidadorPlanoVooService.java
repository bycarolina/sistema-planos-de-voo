package com.pas.planosvoo.domain.service;

import com.pas.planosvoo.domain.entities.Aeronave;
import com.pas.planosvoo.domain.entities.Aeroporto;
import com.pas.planosvoo.domain.entities.Aerovia;
import com.pas.planosvoo.domain.entities.PlanoVoo;
import com.pas.planosvoo.domain.enums.TipoPassagem;
import com.pas.planosvoo.domain.policy.RegraOperacaoAeronave;
import com.pas.planosvoo.domain.vo.SlotHorario;
import com.pas.planosvoo.domain.vo.Trecho;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ValidadorPlanoVooService {

    private final CalculadorSlotsService calculadorSlots;

    public ValidadorPlanoVooService(CalculadorSlotsService calculadorSlots) {
        this.calculadorSlots = calculadorSlots;
    }

    public ResultadoValidacao validar(PlanoVoo plano, VerificadorDisponibilidadeRecursos verificadorDisponibilidade) {
        List<String> erros = new ArrayList<>();
        List<Trecho> trechos = plano.getTrechos();

        if (trechos.isEmpty()) {
            erros.add("O plano de voo deve possuir ao menos um trecho.");
            return ResultadoValidacao.falha(erros);
        }

        Aeronave aeronave = plano.getAeronave();
        RegraOperacaoAeronave regraAeronave = aeronave.getRegraOperacao();
        double autonomiaSegura = aeronave.autonomiaSeguraKm();
        double distanciaAcumulada = 0.0;

        Set<String> slotsAeroviaNoProprioPlano = new HashSet<>();
        Set<String> slotsVagaNoProprioPlano = new HashSet<>();

        for (int i = 0; i < trechos.size(); i++) {
            Trecho atual = trechos.get(i);
            Aerovia aerovia = atual.aerovia();
            boolean primeiro = (i == 0);
            boolean ultimo = (i == trechos.size() - 1);

            if (primeiro && !aerovia.getOrigem().equals(plano.getOrigem())) {
                erros.add("A origem da primeira aerovia (" + aerovia.getOrigem().getCodigo()
                        + ") difere da origem do plano (" + plano.getOrigem().getCodigo() + ").");
            }
            if (!primeiro) {
                Aeroporto destinoAnterior = trechos.get(i - 1).aerovia().getDestino();
                if (!aerovia.getOrigem().equals(destinoAnterior)) {
                    erros.add("Descontinuidade no trecho " + atual.ordem() + ": origem "
                            + aerovia.getOrigem().getCodigo() + " difere do destino anterior " + destinoAnterior.getCodigo() + ".");
                }
            }
            if (ultimo && !aerovia.getDestino().equals(plano.getDestino())) {
                erros.add("O destino da última aerovia (" + aerovia.getDestino().getCodigo()
                        + ") difere do destino final do plano (" + plano.getDestino().getCodigo() + ").");
            }

            LocalDateTime entradaEsperada = primeiro
                    ? plano.getDataHoraPartida()
                    : trechos.get(i - 1).horarioSaidaAeroportoDestino();

            if (!atual.horarioEntrada().truncatedTo(ChronoUnit.SECONDS)
                    .equals(entradaEsperada.truncatedTo(ChronoUnit.SECONDS))) {
                erros.add("Trecho " + atual.ordem() + ": horário de entrada informado (" + atual.horarioEntrada()
                        + ") incompatível com a duração/chegada calculada esperada (" + entradaEsperada + ").");
            }

            LocalDateTime chegadaCalculada = aerovia.calcularHorarioChegada(
                    atual.horarioEntrada(), aeronave.getVelocidadeCruzeiroKmh());

            if (!atual.horarioChegada().truncatedTo(ChronoUnit.SECONDS)
                    .equals(chegadaCalculada.truncatedTo(ChronoUnit.SECONDS))) {
                erros.add("Trecho " + atual.ordem() + ": horário de chegada (" + atual.horarioChegada()
                        + ") incompatível com a duração calculada (" + chegadaCalculada + ").");
            }

            if (!RegraOperacaoAeronave.isAltitudeGeralValida(atual.altitudePes())) {
                erros.add("Trecho " + atual.ordem() + ": altitude " + atual.altitudePes()
                        + " inválida (permitido de 25.000 a 35.000 pés em incrementos de 1.000).");
            }
            erros.addAll(regraAeronave.validar(atual));

            distanciaAcumulada += aerovia.getDistanciaKm();
            if (distanciaAcumulada > autonomiaSegura) {
                erros.add(String.format("Trecho %d: distância acumulada sem reabastecimento (%.1f km) excede 85%% da autonomia (%.1f km).",
                        atual.ordem(), distanciaAcumulada, autonomiaSegura));
            }
            if (atual.tipoPassagem() == TipoPassagem.POUSO) {
                distanciaAcumulada = 0.0;
            }

            if (ultimo && atual.tipoPassagem() != TipoPassagem.POUSO) {
                erros.add("O último trecho deve obrigatoriamente realizar POUSO no aeroporto de destino final.");
            }

            List<SlotHorario> slotsAerovia = calculadorSlots.calcularSlots(atual.horarioEntrada(), atual.horarioChegada());
            for (SlotHorario slot : slotsAerovia) {
                String chaveSlot = aerovia.getIdentificador() + "|" + atual.altitudePes() + "|" + slot;
                if (!slotsAeroviaNoProprioPlano.add(chaveSlot)
                        || verificadorDisponibilidade.aeroviaOcupada(aerovia.getIdentificador(), atual.altitudePes(), slot)) {
                    erros.add("Conflito na aerovia " + aerovia.getIdentificador()
                            + " na altitude " + atual.altitudePes() + " pés no slot " + slot + ".");
                }
            }

            if (atual.tipoPassagem() == TipoPassagem.POUSO) {
                Aeroporto aeroportoPouso = aerovia.getDestino();
                int vaga = atual.vagaPretendida();
                if (!aeroportoPouso.possuiVagaValida(vaga)) {
                    erros.add("Trecho " + atual.ordem() + ": vaga " + vaga + " inexistente no aeroporto "
                            + aeroportoPouso.getCodigo() + " (total de vagas: " + aeroportoPouso.getTotalVagas() + ").");
                } else {
                    List<SlotHorario> slotsVaga = calculadorSlots.calcularSlots(
                            atual.horarioChegada(), atual.horarioSaidaAeroportoDestino());
                    for (SlotHorario slot : slotsVaga) {
                        String chaveVaga = aeroportoPouso.getCodigo() + "|" + vaga + "|" + slot;
                        if (!slotsVagaNoProprioPlano.add(chaveVaga)
                                || verificadorDisponibilidade.vagaOcupada(aeroportoPouso.getCodigo(), vaga, slot)) {
                            erros.add("Vaga " + vaga + " indisponível no aeroporto "
                                    + aeroportoPouso.getCodigo() + " no slot " + slot + ".");
                        }
                    }
                }
            }
        }

        LocalDateTime chegadaFinal = trechos.get(trechos.size() - 1).horarioChegada();
        if (!plano.getDataHoraPartida().toLocalDate().equals(chegadaFinal.toLocalDate())) {
            erros.add("O voo deve iniciar e chegar ao destino final na mesma data ("
                    + plano.getDataHoraPartida().toLocalDate() + "), mas a chegada ocorre em "
                    + chegadaFinal.toLocalDate() + ".");
        }

        return erros.isEmpty() ? ResultadoValidacao.sucesso() : ResultadoValidacao.falha(erros);
    }
}
