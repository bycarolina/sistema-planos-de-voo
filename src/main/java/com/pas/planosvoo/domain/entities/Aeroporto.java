package com.pas.planosvoo.domain.entities;

import com.pas.planosvoo.domain.exception.DominioException;
import java.util.Objects;

public class Aeroporto {
    private final String codigo;
    private final String nome;
    private final int totalVagas;

    public Aeroporto(String codigo, String nome, int totalVagas) {
        if (codigo == null || codigo.isBlank()) {
            throw new DominioException("O código do aeroporto é obrigatório.");
        }
        if (nome == null || nome.isBlank()) {
            throw new DominioException("O nome do aeroporto é obrigatório.");
        }
        if (totalVagas <= 0) {
            throw new DominioException("O aeroporto deve possuir ao menos 1 vaga.");
        }
        this.codigo = codigo.trim().toUpperCase();
        this.nome = nome.trim();
        this.totalVagas = totalVagas;
    }

    public boolean possuiVagaValida(int numeroVaga) {
        return numeroVaga >= 1 && numeroVaga <= totalVagas;
    }

    public String getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public int getTotalVagas() { return totalVagas; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Aeroporto that)) return false;
        return Objects.equals(codigo, that.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }
}
