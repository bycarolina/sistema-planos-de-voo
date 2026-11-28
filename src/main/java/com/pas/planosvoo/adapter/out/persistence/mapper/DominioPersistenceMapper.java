package com.pas.planosvoo.adapter.out.persistence.mapper;

import com.pas.planosvoo.adapter.out.persistence.entity.*;
import com.pas.planosvoo.domain.model.*;
import com.pas.planosvoo.domain.exception.DominioException;
import com.pas.planosvoo.domain.vo.Trecho;
import com.pas.planosvoo.application.port.out.cadastro.ConsultaAeroportoPort;
import com.pas.planosvoo.application.port.out.cadastro.ConsultaAeroviaPort;
import com.pas.planosvoo.domain.exception.RecursoNaoEncontradoException;
import org.springframework.context.annotation.Lazy;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class DominioPersistenceMapper {

    private final ConsultaAeroportoPort aeroportoPort;
    private final ConsultaAeroviaPort aeroviaPort;

    public DominioPersistenceMapper(
            @Lazy ConsultaAeroportoPort aeroportoPort,
            @Lazy ConsultaAeroviaPort aeroviaPort) {
        this.aeroportoPort = aeroportoPort;
        this.aeroviaPort = aeroviaPort;
    }

    private Aeroporto buscarAeroporto(String codigo) {
        return aeroportoPort.buscarPorCodigo(codigo)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Aeroporto nao encontrado: " + codigo));
    }

    private Aerovia buscarAerovia(String identificador) {
        return aeroviaPort.buscarPorIdentificador(identificador)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Aerovia nao encontrada: " + identificador));
    }

    public Aeroporto toDomain(AeroportoJpaEntity entity) {
        return new Aeroporto(entity.getCodigo(), entity.getNome(), entity.getTotalVagas());
    }

    public AeroportoJpaEntity toEntity(Aeroporto domain) {
        return new AeroportoJpaEntity(domain.getCodigo(), domain.getNome(), domain.getTotalVagas());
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

    public Piloto toDomain(PilotoJpaEntity entity) {
        return new Piloto(entity.getIdentificador(), entity.getNome());
    }

    public PilotoJpaEntity toEntity(Piloto domain) {
        return new PilotoJpaEntity(domain.getIdentificador(), domain.getNome());
    }

    public Aeronave toDomain(AeronaveJpaEntity entity) {
        return switch (entity.getCategoria()) {
            case "PARTICULAR" -> new AeronaveParticular(
                    entity.getPrefixo(),
                    entity.getVelocidadeCruzeiroKmh(),
                    entity.getAutonomiaNominalKm(),
                    entity.getEmpresaManutencao()
            );
            case "COMERCIAL_PASSAGEIROS" -> new AeronaveComercialPassageiros(
                    entity.getPrefixo(),
                    entity.getVelocidadeCruzeiroKmh(),
                    entity.getAutonomiaNominalKm(),
                    entity.getCompanhiaAerea(),
                    entity.getCapacidadePassageiros()
            );
            case "COMERCIAL_CARGA" -> new AeronaveComercialCarga(
                    entity.getPrefixo(),
                    entity.getVelocidadeCruzeiroKmh(),
                    entity.getAutonomiaNominalKm(),
                    entity.getCompanhiaAerea(),
                    entity.getCapacidadeCargaToneladas()
            );
            default -> throw new DominioException("Categoria de aeronave desconhecida: " + entity.getCategoria());
        };
    }

    public AeronaveJpaEntity toEntity(Aeronave domain) {
        AeronaveJpaEntity entity = new AeronaveJpaEntity();
        entity.setPrefixo(domain.getPrefixo());
        entity.setVelocidadeCruzeiroKmh(domain.getVelocidadeCruzeiroKmh());
        entity.setAutonomiaNominalKm(domain.getAutonomiaNominalKm());
        entity.setCategoria(domain.getTipoCategoria());

        if (domain instanceof AeronaveParticular p) {
            entity.setEmpresaManutencao(p.getEmpresaManutencao());
        } else if (domain instanceof AeronaveComercialPassageiros pax) {
            entity.setCompanhiaAerea(pax.getCompanhiaAerea());
            entity.setCapacidadePassageiros(pax.getCapacidadePassageiros());
        } else if (domain instanceof AeronaveComercialCarga cargo) {
            entity.setCompanhiaAerea(cargo.getCompanhiaAerea());
            entity.setCapacidadeCargaToneladas(cargo.getCapacidadeCargaToneladas());
        }
        return entity;
    }

    public PlanoVoo toDomain(PlanoVooJpaEntity entity) {
        List<Trecho> trechos = entity.getTrechos().stream()
                .map(t -> new Trecho(
                        t.getOrdem(),
                        buscarAerovia(t.getAerovia()),
                        t.getAltitudePes(),
                        t.getHorarioEntrada(),
                        t.getHorarioChegada(),
                        t.getTipoPassagem(),
                        t.getVagaPretendida(),
                        t.getTempoPermanenciaMinutos()
                ))
                .toList();

        return new PlanoVoo(
                entity.getId(),
                entity.getCriador(),
                toDomain(entity.getPiloto()),
                toDomain(entity.getAeronave()),
                buscarAeroporto(entity.getOrigem()),
                buscarAeroporto(entity.getDestino()),
                entity.getDataHoraPartida(),
                entity.getSituacao(),
                trechos
        );
    }

    public PlanoVooJpaEntity toEntity(PlanoVoo domain) {
        PlanoVooJpaEntity entity = new PlanoVooJpaEntity();
        entity.setId(domain.getId());
        entity.setCriador(domain.getCriador());
        entity.setPiloto(toEntity(domain.getPiloto()));
        entity.setAeronave(toEntity(domain.getAeronave()));
        entity.setOrigem(domain.getOrigem().getCodigo());
        entity.setDestino(domain.getDestino().getCodigo());
        entity.setDataHoraPartida(domain.getDataHoraPartida());
        entity.setSituacao(domain.getSituacao());

        List<TrechoJpaEntity> trechosEntities = domain.getTrechos().stream().map(t -> {
            TrechoJpaEntity te = new TrechoJpaEntity();
            te.setPlanoVoo(entity);
            te.setOrdem(t.ordem());
            te.setAerovia(t.aerovia().getIdentificador());
            te.setAltitudePes(t.altitudePes());
            te.setHorarioEntrada(t.horarioEntrada());
            te.setHorarioChegada(t.horarioChegada());
            te.setTipoPassagem(t.tipoPassagem());
            te.setVagaPretendida(t.vagaPretendida());
            te.setTempoPermanenciaMinutos(t.tempoPermanenciaMinutos());
            return te;
        }).toList();

        entity.getTrechos().clear();
        entity.getTrechos().addAll(trechosEntities);
        return entity;
    }

    public UsuarioSistema toDomain(UsuarioSistemaJpaEntity entity) {
        return new UsuarioSistema(
                entity.getId(),
                entity.getUsername(),
                entity.getSenha(),
                entity.getPerfil()
        );
    }

    public UsuarioSistemaJpaEntity toEntity(UsuarioSistema domain) {
        return new UsuarioSistemaJpaEntity(
                domain.getId(),
                domain.getUsername(),
                domain.getSenha(),
                domain.getPerfil()
        );
    }
}
