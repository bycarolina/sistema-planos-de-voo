package com.pas.cadastro.adapter.out.persistence.mapper;

import com.pas.cadastro.adapter.out.persistence.entity.AeroportoJpaEntity;
import com.pas.cadastro.adapter.out.persistence.entity.AeroviaJpaEntity;
import com.pas.cadastro.domain.model.Aeroporto;
import com.pas.cadastro.domain.model.Aerovia;
import org.springframework.stereotype.Component;

@Component
public class DominioPersistenceMapper {

    public Aeroporto toDomain(AeroportoJpaEntity entity) {
        return new Aeroporto(
                entity.getCodigo(),
                entity.getNome(),
                entity.getTotalVagas()
        );
    }

    public AeroportoJpaEntity toEntity(Aeroporto domain) {
        return new AeroportoJpaEntity(
                domain.getCodigo(),
                domain.getNome(),
                domain.getTotalVagas()
        );
    }

    public Aerovia toDomain(AeroviaJpaEntity entity) {
        return new Aerovia(
                entity.getIdentificador(),
                toDomain(entity.getOrigem()),
                toDomain(entity.getDestino()),
                entity.getDistanciaKm()
        );
    }

    public AeroviaJpaEntity toEntity(Aerovia domain) {
        return new AeroviaJpaEntity(
                domain.getIdentificador(),
                toEntity(domain.getOrigem()),
                toEntity(domain.getDestino()),
                domain.getDistanciaKm()
        );
    }
}