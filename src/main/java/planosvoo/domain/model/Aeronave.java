
package planosvoo.domain.model;

import java.time.LocalDateTime;

public abstract class Aeronave {

    private final String prefixo;
    private final double velocidadeCruzeiro;
    private final double autonomia;

    protected Aeronave(
        String prefixo,
        double velocidadeCruzeiro,
        double autonomia
    ) {
        if (prefixo == null || prefixo.isBlank()) {
            throw new IllegalArgumentException(
                "O prefixo da aeronave é obrigatório."
            );
        }

        if (!Double.isFinite(velocidadeCruzeiro)
                || velocidadeCruzeiro <= 0) {
            throw new IllegalArgumentException(
                "A velocidade de cruzeiro deve ser positiva."
            );
        }

        if (!Double.isFinite(autonomia) || autonomia <= 0) {
            throw new IllegalArgumentException(
                "A autonomia deve ser positiva."
            );
        }

        this.prefixo = prefixo;
        this.velocidadeCruzeiro = velocidadeCruzeiro;
        this.autonomia = autonomia;
    }

    public String getPrefixo() {
        return prefixo;
    }

    public double getVelocidadeCruzeiro() {
        return velocidadeCruzeiro;
    }

    public double getAutonomia() {
        return autonomia;
    }

    public double getAutonomiaSegura() {
        return autonomia * 0.85;
    }

    protected boolean altitudeNaFaixa(int altitude) {
        return altitude >= 25000
            && altitude <= 35000
            && altitude % 1000 == 0;
    }

    public abstract boolean podeOperar(
        int altitude,
        LocalDateTime inicio,
        LocalDateTime fim
    );
}
