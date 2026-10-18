
package planosvoo.domain.model;

public class Piloto {

    private Long identificador;
    private String nome;

    public Piloto(Long identificador, String nome) {
        if (identificador == null || identificador <= 0) {
            throw new IllegalArgumentException(
                "O identificador do piloto deve ser positivo."
            );
        }

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                "O nome do piloto é obrigatório."
            );
        }

        this.identificador = identificador;
        this.nome = nome;
    }

    public Long getIdentificador() {
        return identificador;
    }

    public String getNome() {
        return nome;
    }
}
