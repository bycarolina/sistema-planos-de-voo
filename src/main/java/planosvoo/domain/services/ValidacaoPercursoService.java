
package planosvoo.domain.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import planosvoo.domain.model.PlanoDeVoo;
import planosvoo.domain.model.Trecho;
import planosvoo.domain.model.TipoPassagem;

public class ValidacaoPercursoService {

    public List<String> validar(PlanoDeVoo plano) {
        if (plano == null) {
            throw new IllegalArgumentException(
                "O plano de voo é obrigatório."
            );
        }

        List<String> erros = new ArrayList<>();
        List<Trecho> trechos = plano.getTrechos();

        if (trechos.isEmpty()) {
            erros.add("O plano deve possuir pelo menos um trecho.");
            return erros;
        }

        Trecho primeiro = trechos.get(0);
        Trecho ultimo = trechos.get(trechos.size() - 1);

        if (!primeiro.getAerovia().getOrigem().getCodigo()
                .equals(plano.getOrigem().getCodigo())) {
            erros.add(
                "A primeira aerovia deve partir do aeroporto de origem."
            );
        }

        if (!primeiro.getHorarioEntrada()
                .equals(plano.getDataHoraPartida())) {
            erros.add(
                "O primeiro trecho deve começar no horário de partida."
            );
        }

        for (int i = 1; i < trechos.size(); i++) {
            Trecho anterior = trechos.get(i - 1);
            Trecho atual = trechos.get(i);

            String destinoAnterior =
                anterior.getAerovia().getDestino().getCodigo();

            String origemAtual =
                atual.getAerovia().getOrigem().getCodigo();

            if (!destinoAnterior.equals(origemAtual)) {
                erros.add(
                    "Os trechos " + i + " e " + (i + 1)
                    + " não possuem continuidade entre aeroportos."
                );
            }

            LocalDateTime horarioEsperado =
                anterior.getHorarioSaidaAeroporto();

            if (!atual.getHorarioEntrada().equals(horarioEsperado)) {
                erros.add(
                    "O horário de entrada do trecho " + (i + 1)
                    + " não corresponde ao horário esperado."
                );
            }
        }

        if (!ultimo.getAerovia().getDestino().getCodigo()
                .equals(plano.getDestino().getCodigo())) {
            erros.add(
                "A última aerovia deve terminar no aeroporto de destino."
            );
        }

        if (ultimo.getTipoPassagem() != TipoPassagem.POUSO) {
            erros.add(
                "O último trecho deve terminar obrigatoriamente em pouso."
            );
        }

        if (!ultimo.getHorarioChegada().toLocalDate()
                .equals(plano.getDataHoraPartida().toLocalDate())) {
            erros.add(
                "A chegada ao destino deve ocorrer no mesmo dia da partida."
            );
        }

        return erros;
    }
}
