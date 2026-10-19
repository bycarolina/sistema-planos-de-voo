
package planosvoo.adapters.out.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

import planosvoo.application.ports.out.AeronaveRepositoryPort;
import planosvoo.application.ports.out.AeroportoRepositoryPort;
import planosvoo.application.ports.out.AeroviaRepositoryPort;
import planosvoo.application.ports.out.PilotoRepositoryPort;
import planosvoo.application.ports.out.PlanoDeVooRepositoryPort;
import planosvoo.domain.model.*;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class PlanoDeVooJdbcAdapter implements PlanoDeVooRepositoryPort {

    private final JdbcTemplate jdbc;
    private final PilotoRepositoryPort pilotos;
    private final AeronaveRepositoryPort aeronaves;
    private final AeroportoRepositoryPort aeroportos;
    private final AeroviaRepositoryPort aerovias;

    public PlanoDeVooJdbcAdapter(
            JdbcTemplate jdbc,
            PilotoRepositoryPort pilotos,
            AeronaveRepositoryPort aeronaves,
            AeroportoRepositoryPort aeroportos,
            AeroviaRepositoryPort aerovias) {
        this.jdbc = jdbc;
        this.pilotos = pilotos;
        this.aeronaves = aeronaves;
        this.aeroportos = aeroportos;
        this.aerovias = aerovias;
    }

    @Override
    @Transactional
    public PlanoDeVoo salvar(PlanoDeVoo plano) {
        Long id = plano.getIdentificador();

        if (id == null) {
            GeneratedKeyHolder chave = new GeneratedKeyHolder();

            jdbc.update(conexao -> {
                var ps = conexao.prepareStatement(
                        "INSERT INTO plano_de_voo "
                                + "(piloto_id, aeronave_prefixo, origem_codigo, "
                                + "destino_codigo, data_hora_partida, situacao) "
                                + "VALUES (?, ?, ?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS);

                preencherPlano(ps, plano);
                return ps;
            }, chave);

            id = chave.getKey().longValue();
        } else {
            int alterados = jdbc.update(
                    "UPDATE plano_de_voo SET "
                            + "piloto_id = ?, aeronave_prefixo = ?, "
                            + "origem_codigo = ?, destino_codigo = ?, "
                            + "data_hora_partida = ?, situacao = ? "
                            + "WHERE id = ?",
                    plano.getPiloto().getIdentificador(),
                    plano.getAeronave().getPrefixo(),
                    plano.getOrigem().getCodigo(),
                    plano.getDestino().getCodigo(),
                    plano.getDataHoraPartida(),
                    plano.getSituacao().name(),
                    id);

            if (alterados == 0) {
                throw new IllegalArgumentException(
                        "Plano não encontrado: " + id);
            }
        }

        jdbc.update("DELETE FROM trecho WHERE plano_id = ?", id);

        int ordem = 1;
        for (Trecho trecho : plano.getTrechos()) {
            Pouso pouso = trecho.getPouso();

            jdbc.update(
                    "INSERT INTO trecho "
                            + "(plano_id, ordem, aerovia_identificador, "
                            + "altitude, horario_entrada, tipo_passagem, "
                            + "vaga_pretendida, tempo_permanencia) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                    id,
                    ordem++,
                    trecho.getAerovia().getIdentificador(),
                    trecho.getAltitude(),
                    trecho.getHorarioEntrada(),
                    trecho.getTipoPassagem().name(),
                    pouso == null ? null : pouso.getVagaPretendida(),
                    pouso == null ? null : pouso.getTempoPermanencia());
        }

        return buscarPorId(id).orElseThrow();
    }

    private void preencherPlano(
            java.sql.PreparedStatement ps,
            PlanoDeVoo plano) throws SQLException {
        ps.setLong(1, plano.getPiloto().getIdentificador());
        ps.setString(2, plano.getAeronave().getPrefixo());
        ps.setString(3, plano.getOrigem().getCodigo());
        ps.setString(4, plano.getDestino().getCodigo());
        ps.setObject(5, plano.getDataHoraPartida());
        ps.setString(6, plano.getSituacao().name());
    }

    @Override
    public Optional<PlanoDeVoo> buscarPorId(Long id) {
        return jdbc.query(
                "SELECT * FROM plano_de_voo WHERE id = ?",
                (rs, row) -> mapear(rs),
                id).stream().findFirst();
    }

    @Override
    public List<PlanoDeVoo> listarTodos() {
        return jdbc.query(
                "SELECT * FROM plano_de_voo ORDER BY id",
                (rs, row) -> mapear(rs));
    }

    @Override
    public List<PlanoDeVoo> buscarPorSituacao(
            SituacaoPlano situacao) {
        return jdbc.query(
                "SELECT * FROM plano_de_voo "
                        + "WHERE situacao = ? ORDER BY id",
                (rs, row) -> mapear(rs),
                situacao.name());
    }

    private PlanoDeVoo mapear(ResultSet rs)
            throws SQLException {
        Long id = rs.getLong("id");

        Piloto piloto = pilotos.buscarPorId(
                rs.getLong("piloto_id")).orElseThrow();

        Aeronave aeronave = aeronaves.buscarPorPrefixo(
                rs.getString("aeronave_prefixo")).orElseThrow();

        Aeroporto origem = aeroportos.buscarPorCodigo(
                rs.getString("origem_codigo")).orElseThrow();

        Aeroporto destino = aeroportos.buscarPorCodigo(
                rs.getString("destino_codigo")).orElseThrow();

        LocalDateTime partida = rs.getTimestamp(
                "data_hora_partida").toLocalDateTime();

        PlanoDeVoo plano = new PlanoDeVoo(
                id, piloto, aeronave, origem, destino, partida);

        List<Trecho> trechos = jdbc.query(
                "SELECT * FROM trecho "
                        + "WHERE plano_id = ? ORDER BY ordem",
                (trechoRs, row) -> {
                    Aerovia aerovia = aerovias.buscarPorIdentificador(
                            trechoRs.getString("aerovia_identificador")).orElseThrow();

                    TipoPassagem passagem = TipoPassagem.valueOf(
                            trechoRs.getString("tipo_passagem"));

                    Pouso pouso = null;
                    if (passagem == TipoPassagem.POUSO) {
                        pouso = new Pouso(
                                trechoRs.getInt("vaga_pretendida"),
                                trechoRs.getInt("tempo_permanencia"));
                    }

                    return new Trecho(
                            aerovia,
                            trechoRs.getInt("altitude"),
                            trechoRs.getTimestamp(
                                    "horario_entrada").toLocalDateTime(),
                            passagem,
                            pouso,
                            aeronave);
                },
                id);

        plano.substituirPercurso(trechos);

        SituacaoPlano situacao = SituacaoPlano.valueOf(
                rs.getString("situacao"));

        if (situacao == SituacaoPlano.APROVADO) {
            plano.aprovar();
        } else if (situacao == SituacaoPlano.ABANDONADO) {
            plano.abandonar();
        } else if (situacao == SituacaoPlano.CANCELADO) {
            plano.aprovar();
            plano.cancelar(LocalDateTime.MIN);
        }

        return plano;
    }
}
