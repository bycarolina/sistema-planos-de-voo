
package planosvoo.domain.model;

import java.time.LocalDateTime;

public class ReservaAerovia {

    private final Long identificador;
    private final Long identificadorPlano;
    private final Aerovia aerovia;
    private final int altitude;
    private final LocalDateTime inicioSlot;

    public ReservaAerovia(
        Long identificador,
        Long identificadorPlano,
        Aerovia aerovia,
        int altitude,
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

        if (aerovia == null || inicioSlot == null) {
            throw new IllegalArgumentException(
                "Aerovia e horário do slot são obrigatórios."
            );
        }

        if (altitude < 25000 || altitude > 35000
                || altitude % 1000 != 0) {
            throw new IllegalArgumentException(
                "A altitude informada é inválida."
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
        this.aerovia = aerovia;
        this.altitude = altitude;
        this.inicioSlot = inicioSlot;
    }

    public Long getIdentificador() {
        return identificador;
    }

    public Long getIdentificadorPlano() {
        return identificadorPlano;
    }

    public Aerovia getAerovia() {
        return aerovia;
    }

    public int getAltitude() {
        return altitude;
    }

    public LocalDateTime getInicioSlot() {
        return inicioSlot;
    }
}
