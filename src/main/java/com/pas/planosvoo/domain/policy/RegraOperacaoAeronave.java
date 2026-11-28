package com.pas.planosvoo.domain.policy;

import com.pas.planosvoo.domain.vo.Trecho;
import java.util.ArrayList;
import java.util.List;

public interface RegraOperacaoAeronave {
    int ALTITUDE_MINIMA_PES = 25_000;
    int ALTITUDE_MAXIMA_PES = 35_000;
    int INCREMENTO_ALTITUDE_PES = 1_000;

    static boolean isAltitudeGeralValida(int altitudePes) {
        return altitudePes >= ALTITUDE_MINIMA_PES
                && altitudePes <= ALTITUDE_MAXIMA_PES
                && altitudePes % INCREMENTO_ALTITUDE_PES == 0;
    }

    static List<Integer> listarTodasAltitudesValidas() {
        List<Integer> altitudes = new ArrayList<>();
        for (int alt = ALTITUDE_MINIMA_PES; alt <= ALTITUDE_MAXIMA_PES; alt += INCREMENTO_ALTITUDE_PES) {
            altitudes.add(alt);
        }
        return altitudes;
    }

    List<String> validar(Trecho trecho);
}
