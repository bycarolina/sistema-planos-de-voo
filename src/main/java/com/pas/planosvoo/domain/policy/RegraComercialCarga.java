package com.pas.planosvoo.domain.policy;

import com.pas.planosvoo.domain.vo.Trecho;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class RegraComercialCarga implements RegraOperacaoAeronave {
    private static final LocalTime LIMITE_EXCLUSIVO = LocalTime.of(6, 0);

    @Override
    public List<String> validar(Trecho trecho) {
        List<String> erros = new ArrayList<>();
        if (!RegraOperacaoAeronave.isAltitudeGeralValida(trecho.altitudePes())) {
            erros.add("Trecho " + trecho.ordem() + ": altitude fora da faixa permitida (25.000 a 35.000 pes em incrementos de 1.000).");
        }
        boolean mesmaData = trecho.horarioEntrada().toLocalDate().equals(trecho.horarioChegada().toLocalDate());
        boolean entradaAntesDasSeis = trecho.horarioEntrada().toLocalTime().isBefore(LIMITE_EXCLUSIVO);
        boolean terminaAntesDasSeis = trecho.horarioChegada().toLocalTime().isBefore(LIMITE_EXCLUSIVO);

        if (!mesmaData || !entradaAntesDasSeis || !terminaAntesDasSeis) {
            erros.add("Trecho " + trecho.ordem() + ": aeronave comercial de carga so pode utilizar aerovias entre 00:00 (inclusive) e 06:00 (exclusive).");
        }
        return erros;
    }
}
