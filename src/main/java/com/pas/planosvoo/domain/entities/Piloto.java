package com.pas.planosvoo.domain.entities;

import com.pas.planosvoo.domain.exception.DominioException;
import java.util.Objects;

public class Piloto {
    private final String identificador;
    private final String nome;

    public Piloto(String identificador, String nome) {
        if (identificador == null || identificador.isBlank()) {
            throw new DominioException("O identificador do piloto é obrigatório.");
        }
        if (nome == null || nome.isBlank()) {
            throw new DominioException("O nome do piloto é obrigatório.");
        }
        this.identificador = identificador.trim();
        this.nome = nome.trim();
    }

    public String getIdentificador() { return identificador; }
    public String getNome() { return nome; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Piloto piloto)) return false;
        return Objects.equals(identificador, piloto.identificador);
    }

    @Override
    public int hashCode() {
        return Objects.hash(identificador);
    }
}
