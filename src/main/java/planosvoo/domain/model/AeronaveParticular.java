
package planosvoo.domain.model;

import java.time.LocalDateTime;

public class AeronaveParticular extends Aeronave {

    private final String empresaManutencao;

    public AeronaveParticular(
        String prefixo,
        double velocidadeCruzeiro,
        double autonomia,
        String empresaManutencao
    ) {
        super(prefixo, velocidadeCruzeiro, autonomia);

        if (empresaManutencao == null
                || empresaManutencao.isBlank()) {
            throw new IllegalArgumentException(
                "A empresa de manutenção é obrigatória."
            );
        }

        this.empresaManutencao = empresaManutencao;
    }

    public String getEmpresaManutencao() {
        return empresaManutencao;
    }

    @Override
    public boolean podeOperar(
        int altitude,
        LocalDateTime inicio,
        LocalDateTime fim
    ) {
        return altitudeNaFaixa(altitude)
            && altitude <= 27000
            && inicio != null
            && fim != null
            && fim.isAfter(inicio);
    }
}
