
package planosvoo.adapters.out.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import planosvoo.application.ports.out.AeroviaRepositoryPort;
import planosvoo.application.ports.out.ReservaAeroviaRepositoryPort;
import planosvoo.domain.model.Aerovia;
import planosvoo.domain.model.ReservaAerovia;

@Repository
public class ReservaAeroviaJdbcAdapter
        implements ReservaAeroviaRepositoryPort {

    private final JdbcTemplate jdbc;
    private final AeroviaRepositoryPort aerovias;

    public ReservaAeroviaJdbcAdapter(
        JdbcTemplate jdbc,
        AeroviaRepositoryPort aerovias
    ) {
        this.jdbc = jdbc;
        this.aerovias = aerovias;
    }

    @Override
    public boolean existeConflito(
        String identificadorAerovia,
        int altitude,
        LocalDateTime inicioSlot
    ) {
        Integer quantidade = jdbc.queryForObject(
            "SELECT COUNT(*) FROM reserva_aerovia "
                + "WHERE aerovia_identificador = ? "
                + "AND altitude = ? AND inicio_slot = ?",
            Integer.class,
            identificadorAerovia,
            altitude,
            inicioSlot
        );

        return quantidade != null && quantidade > 0;
    }

    @Override
    public List<ReservaAerovia> buscarPorPlano(Long idPlano) {
        return jdbc.query(
            "SELECT * FROM reserva_aerovia "
                + "WHERE plano_id = ? ORDER BY inicio_slot",
            (rs, row) -> mapear(rs),
            idPlano
        );
    }

    @Override
    public List<ReservaAerovia> buscarPorAeroviaEData(
        String identificadorAerovia,
        LocalDateTime inicio,
        LocalDateTime fim
    ) {
        return jdbc.query(
            "SELECT * FROM reserva_aerovia "
                + "WHERE aerovia_identificador = ? "
                + "AND inicio_slot >= ? AND inicio_slot < ? "
                + "ORDER BY inicio_slot",
            (rs, row) -> mapear(rs),
            identificadorAerovia,
            inicio,
            fim
        );
    }

    @Override
    public void salvarTodas(List<ReservaAerovia> reservas) {
        for (ReservaAerovia reserva : reservas) {
            jdbc.update(
                "INSERT INTO reserva_aerovia "
                    + "(plano_id, aerovia_identificador, "
                    + "altitude, inicio_slot) VALUES (?, ?, ?, ?)",
                reserva.getIdentificadorPlano(),
                reserva.getAerovia().getIdentificador(),
                reserva.getAltitude(),
                reserva.getInicioSlot()
            );
        }
    }

    @Override
    public void excluirPorPlano(Long idPlano) {
        jdbc.update(
            "DELETE FROM reserva_aerovia WHERE plano_id = ?",
            idPlano
        );
    }

    private ReservaAerovia mapear(ResultSet rs)
            throws SQLException {

        Aerovia aerovia = aerovias.buscarPorIdentificador(
            rs.getString("aerovia_identificador")
        ).orElseThrow();

        return new ReservaAerovia(
            rs.getLong("id"),
            rs.getLong("plano_id"),
            aerovia,
            rs.getInt("altitude"),
            rs.getTimestamp("inicio_slot").toLocalDateTime()
        );
    }
}
