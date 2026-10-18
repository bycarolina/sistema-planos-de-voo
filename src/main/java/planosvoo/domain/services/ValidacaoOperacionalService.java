
package planosvoo.domain.services;

import java.util.ArrayList;
import java.util.List;

import planosvoo.domain.model.Aeronave;
import planosvoo.domain.model.PlanoDeVoo;
import planosvoo.domain.model.Trecho;
import planosvoo.domain.model.TipoPassagem;

public class ValidacaoOperacionalService {

    public List<String> validar(PlanoDeVoo plano) {
        if (plano == null) {
            throw new IllegalArgumentException(
                "O plano de voo é obrigatório."
            );
        }

        List<String> erros = new ArrayList<>();
        Aeronave aeronave = plano.getAeronave();

        double distanciaDesdeAbastecimento = 0;
        double autonomiaSegura = aeronave.getAutonomiaSegura();

        List<Trecho> trechos = plano.getTrechos();

        for (int i = 0; i < trechos.size(); i++) {
            Trecho trecho = trechos.get(i);

            if (!aeronave.podeOperar(
                    trecho.getAltitude(),
                    trecho.getHorarioEntrada(),
                    trecho.getHorarioChegada())) {

                erros.add(
                    "O trecho " + (i + 1)
                    + " não respeita as restrições operacionais da aeronave."
                );
            }

            distanciaDesdeAbastecimento +=
                trecho.getAerovia().getDistancia();

            if (distanciaDesdeAbastecimento > autonomiaSegura) {
                erros.add(
                    "O trecho " + (i + 1)
                    + " ultrapassa a autonomia segura da aeronave."
                );
            }

            if (trecho.getTipoPassagem() == TipoPassagem.POUSO) {
                distanciaDesdeAbastecimento = 0;
            }
        }

        return erros;
    }
}
