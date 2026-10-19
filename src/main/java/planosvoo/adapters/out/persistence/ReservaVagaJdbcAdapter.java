
package planosvoo.adapters.out.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import planosvoo.application.ports.out.AeroportoRepositoryPort;
import planosvoo.application.ports.out.ReservaVagaRepositoryPort;
import planosvoo.domain.model.Aeroporto;
import planosvoo.domain.model.ReservaVaga;

@Repository
public class ReservaVagaJdbcAdapter
        implements ReservaVagaRepositoryPort {

    private final JdbcTemplate jdbc;
    private final AeroportoRepositoryPort aeroportos;

    public ReservaVagaJdbcAdapter(
        JdbcTemplate jdbc,
        AeroportoRepositoryPort aeroportos
    ) {
        this.jdbc = jdbc;
        this.aeroportos = aeroportos;
    }

    @Override
    public boolean existeConflito(
        String codigoAeroporto,
        int numeroVaga,
        LocalDateTime inicioSlot
    ) {
        Integer quantidade = jdbc.queryForObject(
            "SELECT COUNT(*) FROM reserva_vaga "
                + "WHERE aeroporto_codigo = ? "
                + "AND numero_vaga = ? AND inicio_slot = ?",
            Integer.class,
            codigoAeroporto,
            numeroVaga,
            inicioSlot
        );

        return quantidade != null && quantidade > 0;
    }

    @Override
    public List<ReservaVaga> buscarPorPlano(Long idPlano) {
        return jdbc.query(
            "SELECT * FROM reserva_vaga "
                + "WHERE plano_id = ? ORDER BY inicio_slot",
            (rs, row) -> mapear(rs),
            idPlano
        );
    }

    @Override
    public List<ReservaVaga> buscarPorAeroportoEData(
        String codigoAeroporto,
        LocalDateTime inicio,
        LocalDateTime fim
    ) {
        return jdbc.query(
            "SELECT * FROM reserva_vaga "
                + "WHERE aeroporto_codigo = ? "
                + "AND inicio_slot >= ? AND inicio_slot < ? "
                + "ORDER BY inicio_slot",
            (rs, row) -> mapear(rs),
            codigoAeroporto,
            inicio,
            fim
        );
    }

    @Override
    public void salvarTodas(List<ReservaVaga> reservas) {
        for (ReservaVaga reserva : reservas) {
            jdbc.update(
                "INSERT INTO reserva_vaga "
                    + "(plano_id, aeroporto_codigo, "
                    + "numero_vaga, inicio_slot) VALUES (?, ?, ?, ?)",
                reserva.getIdentificadorPlano(),
                reserva.getAeroporto().getCodigo(),
                reserva.getNumeroVaga(),
                reserva.getInicioSlot()
            );
        }
    }

    @Override
    public void excluirPorPlano(Long idPlano) {
        jdbc.update(
            "DELETE FROM reserva_vaga WHERE plano_id = ?",
            idPlano
        );
    }

    private ReservaVaga mapear(ResultSet rs)
            throws SQLException {

        Aeroporto aeroporto = aeroportos.buscarPorCodigo(
            rs.getString("aeroporto_codigo")
        ).orElseThrow();

        return new ReservaVaga(
            rs.getLong("id"),
            rs.getLong("plano_id"),
            aeroporto,
            rs.getInt("numero_vaga"),
            rs.getTimestamp("inicio_slot").toLocalDateTime()
        );
    }
}
