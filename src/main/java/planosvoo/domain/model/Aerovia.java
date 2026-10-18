
package planosvoo.domain.model;

public class Aerovia {

    private String identificador;
    private Aeroporto origem;
    private Aeroporto destino;
    private double distancia;

    public Aerovia(
        String identificador,
        Aeroporto origem,
        Aeroporto destino,
        double distancia
    ) {
        if (identificador == null || identificador.isBlank()) {
            throw new IllegalArgumentException(
                "O identificador da aerovia é obrigatório."
            );
        }

        if (origem == null || destino == null) {
            throw new IllegalArgumentException(
                "Origem e destino são obrigatórios."
            );
        }

        if (origem.getCodigo().equals(destino.getCodigo())) {
            throw new IllegalArgumentException(
                "Origem e destino devem ser diferentes."
            );
        }

        if (!Double.isFinite(distancia) || distancia <= 0) {
            throw new IllegalArgumentException(
                "A distância deve ser positiva e finita."
            );
        }

        this.identificador = identificador;
        this.origem = origem;
        this.destino = destino;
        this.distancia = distancia;
    }

    public String getIdentificador() {
        return identificador;
    }

    public Aeroporto getOrigem() {
        return origem;
    }

    public Aeroporto getDestino() {
        return destino;
    }

    public double getDistancia() {
        return distancia;
    }
}
