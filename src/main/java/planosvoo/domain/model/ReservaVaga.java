
package planosvoo.domain.model;

import java.time.LocalDateTime;

public class ReservaVaga {

    private final Long identificador;
    private final Long identificadorPlano;
    private final Aeroporto aeroporto;
    private final int numeroVaga;
    private final LocalDateTime inicioSlot;

    public ReservaVaga(
        Long identificador,
        Long identificadorPlano,
        Aeroporto aeroporto,
        int numeroVaga,
        LocalDateTime inicioSlot
    ) {
        if (identificador != null && identificador <= 0) {
            throw new IllegalArgumentException(
                "O identificador da reserva deve ser positivo."
            );
        }

        if (identificadorPlano == null || identificadorPlano <= 0) {
            throw new IllegalArgumentException(
                "O identificador do plano é obrigatório."
            );
        }

        if (aeroporto == null || inicioSlot == null) {
            throw new IllegalArgumentException(
                "Aeroporto e horário do slot são obrigatórios."
            );
        }

        if (numeroVaga < 1
                || numeroVaga > aeroporto.getQuantidadeVagas()) {
            throw new IllegalArgumentException(
                "A vaga deve estar dentro da capacidade do aeroporto."
            );
        }

        if (inicioSlot.getMinute() != 0
                || inicioSlot.getSecond() != 0
                || inicioSlot.getNano() != 0) {
            throw new IllegalArgumentException(
                "O início do slot deve estar alinhado à hora."
            );
        }

        this.identificador = identificador;
        this.identificadorPlano = identificadorPlano;
        this.aeroporto = aeroporto;
        this.numeroVaga = numeroVaga;
        this.inicioSlot = inicioSlot;
    }

    public Long getIdentificador() {
        return identificador;
    }

    public Long getIdentificadorPlano() {
        return identificadorPlano;
    }

    public Aeroporto getAeroporto() {
        return aeroporto;
    }

    public int getNumeroVaga() {
        return numeroVaga;
    }

    public LocalDateTime getInicioSlot() {
        return inicioSlot;
    }
}
