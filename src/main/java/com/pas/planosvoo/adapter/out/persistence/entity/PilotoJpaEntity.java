package com.pas.planosvoo.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "pilotos")
public class PilotoJpaEntity {

    @Id
    @Column(length = 30)
    private String identificador;

    @Column(nullable = false)
    private String nome;

    public PilotoJpaEntity() {}

    public PilotoJpaEntity(String identificador, String nome) {
        this.identificador = identificador;
        this.nome = nome;
    }

    public String getIdentificador() { return identificador; }
    public void setIdentificador(String identificador) { this.identificador = identificador; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
}
