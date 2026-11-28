package com.pas.planosvoo.domain.entities;

import com.pas.planosvoo.domain.exception.DominioException;
import com.pas.planosvoo.domain.policy.RegraAeronaveParticular;
import com.pas.planosvoo.domain.policy.RegraOperacaoAeronave;

public class AeronaveParticular extends Aeronave {
    private final String empresaManutencao;

    public AeronaveParticular(String prefixo, double velocidadeCruzeiroKmh, double autonomiaNominalKm, String empresaManutencao) {
        super(prefixo, velocidadeCruzeiroKmh, autonomiaNominalKm);
        if (empresaManutencao == null || empresaManutencao.isBlank()) {
            throw new DominioException("A empresa de manutenção é obrigatória para aeronaves particulares.");
        }
        this.empresaManutencao = empresaManutencao.trim();
    }

    @Override
    public RegraOperacaoAeronave getRegraOperacao() {
        return new RegraAeronaveParticular();
    }

    @Override
    public String getTipoCategoria() {
        return "PARTICULAR";
    }

    public String getEmpresaManutencao() { return empresaManutencao; }
}
