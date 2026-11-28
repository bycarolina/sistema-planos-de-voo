package com.pas.planosvoo.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "aeroportos")
public class AeroportoJpaEntity {

    @Id
    @Column(length = 10)
    private String codigo;

    @Column(nullable = false)
    private String nome;

    @Column(name = "total_vagas", nullable = false)
    private int totalVagas;

    public AeroportoJpaEntity() {}

    public AeroportoJpaEntity(String codigo, String nome, int totalVagas) {
        this.codigo = codigo;
        this.nome = nome;
        this.totalVagas = totalVagas;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public int getTotalVagas() { return totalVagas; }
    public void setTotalVagas(int totalVagas) { this.totalVagas = totalVagas; }
}
