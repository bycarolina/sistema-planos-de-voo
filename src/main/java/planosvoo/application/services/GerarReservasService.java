
package planosvoo.application.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import planosvoo.domain.model.PlanoDeVoo;
import planosvoo.domain.model.ReservaAerovia;
import planosvoo.domain.model.ReservaVaga;
import planosvoo.domain.model.Trecho;
import planosvoo.domain.model.TipoPassagem;
import planosvoo.domain.services.CalculoSlotsService;

public class GerarReservasService {

    private final CalculoSlotsService calculoSlots;

    public GerarReservasService(CalculoSlotsService calculoSlots) {
        if (calculoSlots == null) {
            throw new IllegalArgumentException(
                "O serviço de cálculo de slots é obrigatório."
            );
        }

        this.calculoSlots = calculoSlots;
    }

    public List<ReservaAerovia> gerarReservasAerovias(
        PlanoDeVoo plano
    ) {
        validarPlano(plano);

        List<ReservaAerovia> reservas = new ArrayList<>();

        for (Trecho trecho : plano.getTrechos()) {
            List<LocalDateTime> slots = calculoSlots.calcular(
                trecho.getHorarioEntrada(),
                trecho.getHorarioChegada()
            );

            for (LocalDateTime slot : slots) {
                reservas.add(new ReservaAerovia(
                    null,
                    plano.getIdentificador(),
                    trecho.getAerovia(),
                    trecho.getAltitude(),
                    slot
                ));
            }
        }

        return List.copyOf(reservas);
    }

    public List<ReservaVaga> gerarReservasVagas(
        PlanoDeVoo plano
    ) {
        validarPlano(plano);

        List<ReservaVaga> reservas = new ArrayList<>();

        for (Trecho trecho : plano.getTrechos()) {
            if (trecho.getTipoPassagem() != TipoPassagem.POUSO) {
                continue;
            }

            if (trecho.getPouso() == null) {
                throw new IllegalArgumentException(
                    "Trecho com pouso sem dados de estacionamento."
                );
            }

            List<LocalDateTime> slots = calculoSlots.calcular(
                trecho.getHorarioChegada(),
                trecho.getHorarioSaidaAeroporto()
            );

            for (LocalDateTime slot : slots) {
                reservas.add(new ReservaVaga(
                    null,
                    plano.getIdentificador(),
                    trecho.getAerovia().getDestino(),
                    trecho.getPouso().getVagaPretendida(),
                    slot
                ));
            }
        }

        return List.copyOf(reservas);
    }

    private void validarPlano(PlanoDeVoo plano) {
        if (plano == null) {
            throw new IllegalArgumentException(
                "O plano de voo é obrigatório."
            );
        }

        if (plano.getIdentificador() == null) {
            throw new IllegalArgumentException(
                "O plano precisa ter um identificador."
            );
        }
    }
}
