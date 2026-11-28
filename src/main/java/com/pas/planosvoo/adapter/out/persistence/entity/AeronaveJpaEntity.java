package com.pas.planosvoo.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "aeronaves")
public class AeronaveJpaEntity {

    @Id
    @Column(length = 20)
    private String prefixo;

    @Column(nullable = false, length = 40)
    private String categoria;

    @Column(name = "velocidade_cruzeiro_kmh", nullable = false)
    private double velocidadeCruzeiroKmh;

    @Column(name = "autonomia_nominal_km", nullable = false)
    private double autonomiaNominalKm;

    @Column(name = "empresa_manutencao")
    private String empresaManutencao;

    @Column(name = "companhia_aerea")
    private String companhiaAerea;

    @Column(name = "capacidade_passageiros")
    private Integer capacidadePassageiros;

    @Column(name = "capacidade_carga_toneladas")
    private Double capacidadeCargaToneladas;

    public AeronaveJpaEntity() {}

    public String getPrefixo() { return prefixo; }
    public void setPrefixo(String prefixo) { this.prefixo = prefixo; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public double getVelocidadeCruzeiroKmh() { return velocidadeCruzeiroKmh; }
    public void setVelocidadeCruzeiroKmh(double velocidadeCruzeiroKmh) { this.velocidadeCruzeiroKmh = velocidadeCruzeiroKmh; }
    public double getAutonomiaNominalKm() { return autonomiaNominalKm; }
    public void setAutonomiaNominalKm(double autonomiaNominalKm) { this.autonomiaNominalKm = autonomiaNominalKm; }
    public String getEmpresaManutencao() { return empresaManutencao; }
    public void setEmpresaManutencao(String empresaManutencao) { this.empresaManutencao = empresaManutencao; }
    public String getCompanhiaAerea() { return companhiaAerea; }
    public void setCompanhiaAerea(String companhiaAerea) { this.companhiaAerea = companhiaAerea; }
    public Integer getCapacidadePassageiros() { return capacidadePassageiros; }
    public void setCapacidadePassageiros(Integer capacidadePassageiros) { this.capacidadePassageiros = capacidadePassageiros; }
    public Double getCapacidadeCargaToneladas() { return capacidadeCargaToneladas; }
    public void setCapacidadeCargaToneladas(Double capacidadeCargaToneladas) { this.capacidadeCargaToneladas = capacidadeCargaToneladas; }
}
