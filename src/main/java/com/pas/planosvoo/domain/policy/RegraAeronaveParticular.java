package com.pas.planosvoo.domain.policy;

import com.pas.planosvoo.domain.vo.Trecho;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class RegraAeronaveParticular implements RegraOperacaoAeronave {
    private static final Set<Integer> ALTITUDES_PERMITIDAS = Set.of(25_000, 26_000, 27_000);

    @Override
    public List<String> validar(Trecho trecho) {
        List<String> erros = new ArrayList<>();
        if (!ALTITUDES_PERMITIDAS.contains(trecho.altitudePes())) {
            erros.add("Trecho " + trecho.ordem() + ": aeronave particular só pode operar nas altitudes 25.000, 26.000 ou 27.000 pés.");
        }
        return erros;
    }
}
