package com.pas.planosvoo.domain.policy;

import com.pas.planosvoo.domain.vo.Trecho;
import java.util.ArrayList;
import java.util.List;

public class RegraComercialPassageiros implements RegraOperacaoAeronave {
    @Override
    public List<String> validar(Trecho trecho) {
        List<String> erros = new ArrayList<>();
        int alt = trecho.altitudePes();
        if (!RegraOperacaoAeronave.isAltitudeGeralValida(alt) || alt < 28_000) {
            erros.add("Trecho " + trecho.ordem() + ": aeronave comercial de passageiros exige altitude igual ou superior a 28.000 pés (até 35.000 pés).");
        }
        return erros;
    }
}
