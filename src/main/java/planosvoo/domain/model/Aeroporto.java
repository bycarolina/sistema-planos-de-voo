
package planosvoo.domain.model;

public class Aeroporto {

    private String codigo;
    private String nome;
    private int quantidadeVagas;

    public Aeroporto(
        String codigo,
        String nome,
        int quantidadeVagas
    ) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException(
                "O código do aeroporto é obrigatório."
            );
        }

        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException(
                "O nome do aeroporto é obrigatório."
            );
        }

        if (quantidadeVagas <= 0) {
            throw new IllegalArgumentException(
                "A quantidade de vagas deve ser positiva."
            );
        }

        this.codigo = codigo;
        this.nome = nome;
        this.quantidadeVagas = quantidadeVagas;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public int getQuantidadeVagas() {
        return quantidadeVagas;
    }
}
