package com.pas.planosvoo.adapter.in.rest.dto;

import com.pas.planosvoo.domain.model.PlanoVoo;
import com.pas.planosvoo.domain.enums.SituacaoPlano;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record PlanoVooResponse(
        UUID id,
        String criador,
        SituacaoPlano situacao,
        String pilotoId,
        String pilotoNome,
        String aeronavePrefixo,
        String aeronaveCategoria,
        String origemCodigo,
        String destinoCodigo,
        LocalDateTime dataHoraPartida,
        List<TrechoResponse> trechos
) {
    public static PlanoVooResponse from(PlanoVoo p) {
        return new PlanoVooResponse(
                p.getId(),
                p.getCriador(),
                p.getSituacao(),
                p.getPiloto().getIdentificador(),
                p.getPiloto().getNome(),
                p.getAeronave().getPrefixo(),
                p.getAeronave().getTipoCategoria(),
                p.getOrigem().getCodigo(),
                p.getDestino().getCodigo(),
                p.getDataHoraPartida(),
                p.getTrechos().stream().map(TrechoResponse::from).toList()
        );
    }
}
