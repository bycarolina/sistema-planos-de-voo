
package planosvoo.domain.model;

import java.time.LocalDateTime;

public class Trecho {

    private final Aerovia aerovia;
    private final int altitude;
    private final LocalDateTime horarioEntrada;
    private final LocalDateTime horarioChegada;
    private final TipoPassagem tipoPassagem;
    private final Pouso pouso;

    public Trecho(
        Aerovia aerovia,
        int altitude,
        LocalDateTime horarioEntrada,
        TipoPassagem tipoPassagem,
        Pouso pouso,
        Aeronave aeronave
    ) {
        if (aerovia == null || aeronave == null) {
            throw new IllegalArgumentException(
                "Aerovia e aeronave são obrigatórias."
            );
        }

        if (horarioEntrada == null || tipoPassagem == null) {
            throw new IllegalArgumentException(
                "Horário e tipo de passagem são obrigatórios."
            );
        }

        if (altitude < 25000 || altitude > 35000
                || altitude % 1000 != 0) {
            throw new IllegalArgumentException(
                "A altitude deve estar entre 25000 e 35000 pés, em intervalos de 1000."
            );
        }

        if (tipoPassagem == TipoPassagem.POUSO && pouso == null) {
            throw new IllegalArgumentException(
                "Um pouso exige vaga e tempo de permanência."
            );
        }

        if (tipoPassagem == TipoPassagem.SOBREVOO && pouso != null) {
            throw new IllegalArgumentException(
                "Um sobrevoo não pode possuir dados de pouso."
            );
        }

        this.aerovia = aerovia;
        this.altitude = altitude;
        this.horarioEntrada = horarioEntrada;
        this.tipoPassagem = tipoPassagem;
        this.pouso = pouso;

        double duracaoSegundos =
            (aerovia.getDistancia()
                / aeronave.getVelocidadeCruzeiro()) * 3600;

        long segundos = (long) Math.ceil(duracaoSegundos);

        this.horarioChegada = horarioEntrada.plusSeconds(segundos);
    }

    public Aerovia getAerovia() {
        return aerovia;
    }

    public int getAltitude() {
        return altitude;
    }

    public LocalDateTime getHorarioEntrada() {
        return horarioEntrada;
    }

    public LocalDateTime getHorarioChegada() {
        return horarioChegada;
    }

    public TipoPassagem getTipoPassagem() {
        return tipoPassagem;
    }

    public Pouso getPouso() {
        return pouso;
    }

    public LocalDateTime getHorarioSaidaAeroporto() {
        if (tipoPassagem == TipoPassagem.POUSO) {
            return horarioChegada.plusMinutes(
                pouso.getTempoPermanencia()
            );
        }

        return horarioChegada;
    }
}
