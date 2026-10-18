
package planosvoo.domain.model;

public class Pouso {

    private final int vagaPretendida;
    private final int tempoPermanencia;

    public Pouso(int vagaPretendida, int tempoPermanencia) {
        if (vagaPretendida <= 0) {
            throw new IllegalArgumentException(
                "A vaga pretendida deve ser positiva."
            );
        }

        if (tempoPermanencia <= 0) {
            throw new IllegalArgumentException(
                "O tempo de permanência deve ser positivo."
            );
        }

        this.vagaPretendida = vagaPretendida;
        this.tempoPermanencia = tempoPermanencia;
    }

    public int getVagaPretendida() {
        return vagaPretendida;
    }

    public int getTempoPermanencia() {
        return tempoPermanencia;
    }
}
