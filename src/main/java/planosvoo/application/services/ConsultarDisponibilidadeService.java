
package planosvoo.application.services;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import planosvoo.application.ports.out.ReservaAeroviaRepositoryPort;
import planosvoo.application.ports.out.ReservaVagaRepositoryPort;
import planosvoo.domain.model.PlanoDeVoo;
import planosvoo.domain.model.Trecho;
import planosvoo.domain.model.TipoPassagem;
import planosvoo.domain.services.CalculoSlotsService;

public class ConsultarDisponibilidadeService {

    private final ReservaAeroviaRepositoryPort reservaAeroviaRepository;
    private final ReservaVagaRepositoryPort reservaVagaRepository;
    private final CalculoSlotsService calculoSlots;

    public ConsultarDisponibilidadeService(
        ReservaAeroviaRepositoryPort reservaAeroviaRepository,
        ReservaVagaRepositoryPort reservaVagaRepository,
        CalculoSlotsService calculoSlots
    ) {
        if (reservaAeroviaRepository == null
                || reservaVagaRepository == null
                || calculoSlots == null) {
            throw new IllegalArgumentException(
                "As dependências de disponibilidade são obrigatórias."
            );
        }

        this.reservaAeroviaRepository = reservaAeroviaRepository;
        this.reservaVagaRepository = reservaVagaRepository;
        this.calculoSlots = calculoSlots;
    }

    public boolean aeroviaDisponivel(
        String identificadorAerovia,
        int altitude,
        LocalDateTime inicio,
        LocalDateTime fim
    ) {
        List<LocalDateTime> slots = calculoSlots.calcular(
            inicio, fim
        );

        for (LocalDateTime slot : slots) {
            if (reservaAeroviaRepository.existeConflito(
                    identificadorAerovia, altitude, slot)) {
                return false;
            }
        }

        return true;
    }

    public boolean vagaDisponivel(
        String codigoAeroporto,
        int numeroVaga,
        LocalDateTime inicio,
        LocalDateTime fim
    ) {
        List<LocalDateTime> slots = calculoSlots.calcular(
            inicio, fim
        );

        for (LocalDateTime slot : slots) {
            if (reservaVagaRepository.existeConflito(
                    codigoAeroporto, numeroVaga, slot)) {
                return false;
            }
        }

        return true;
    }

    public List<String> verificarConflitos(PlanoDeVoo plano) {
        if (plano == null) {
            throw new IllegalArgumentException(
                "O plano de voo é obrigatório."
            );
        }

        List<String> conflitos = new ArrayList<>();

        for (Trecho trecho : plano.getTrechos()) {
            verificarAerovia(trecho, conflitos);

            if (trecho.getTipoPassagem() == TipoPassagem.POUSO) {
                verificarVaga(trecho, conflitos);
            }
        }

        return List.copyOf(conflitos);
    }

    private void verificarAerovia(
        Trecho trecho,
        List<String> conflitos
    ) {
        boolean disponivel = aeroviaDisponivel(
            trecho.getAerovia().getIdentificador(),
            trecho.getAltitude(),
            trecho.getHorarioEntrada(),
            trecho.getHorarioChegada()
        );

        if (!disponivel) {
            conflitos.add(
                "Conflito na aerovia "
                    + trecho.getAerovia().getIdentificador()
                    + " na altitude "
                    + trecho.getAltitude()
                    + " pés."
            );
        }
    }

    private void verificarVaga(
        Trecho trecho,
        List<String> conflitos
    ) {
        if (trecho.getPouso() == null) {
            conflitos.add(
                "Trecho com pouso sem dados de estacionamento."
            );
            return;
        }

        LocalDateTime chegada = trecho.getHorarioChegada();
        LocalDateTime saida = trecho.getHorarioSaidaAeroporto();

        boolean disponivel = vagaDisponivel(
            trecho.getAerovia().getDestino().getCodigo(),
            trecho.getPouso().getVagaPretendida(),
            chegada,
            saida
        );

        if (!disponivel) {
            conflitos.add(
                "Conflito na vaga "
                    + trecho.getPouso().getVagaPretendida()
                    + " do aeroporto "
                    + trecho.getAerovia().getDestino().getCodigo()
                    + "."
            );
        }
    }
}
