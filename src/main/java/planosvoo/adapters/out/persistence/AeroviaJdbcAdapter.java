
package planosvoo.adapters.out.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import planosvoo.application.ports.out.AeroviaRepositoryPort;
import planosvoo.domain.model.Aerovia;
import planosvoo.domain.model.Aeroporto;
import planosvoo.application.ports.out.AeroportoRepositoryPort;

@Repository
public class AeroviaJdbcAdapter implements AeroviaRepositoryPort {

    private final JdbcTemplate jdbc;
    private final AeroportoRepositoryPort aeroportos;

    public AeroviaJdbcAdapter(
        JdbcTemplate jdbc,
        AeroportoRepositoryPort aeroportos
    ) {
        this.jdbc = jdbc;
        this.aeroportos = aeroportos;
    }

    @Override
    public Optional<Aerovia> buscarPorIdentificador(String id) {
        return jdbc.query(
            "SELECT * FROM aerovia WHERE identificador = ?",
            (rs, row) -> mapear(rs),
            id
        ).stream().findFirst();
    }

    @Override
    public List<Aerovia> listarTodas() {
        return jdbc.query(
            "SELECT * FROM aerovia ORDER BY identificador",
            (rs, row) -> mapear(rs)
        );
    }

    @Override
    public Aerovia salvar(Aerovia aerovia) {
        if (buscarPorIdentificador(
                aerovia.getIdentificador()).isPresent()) {
            throw new IllegalStateException(
                "Aerovia já cadastrada: "
                    + aerovia.getIdentificador()
            );
        }

        jdbc.update(
            "INSERT INTO aerovia "
                + "(identificador, origem_codigo, "
                + "destino_codigo, distancia) VALUES (?, ?, ?, ?)",
            aerovia.getIdentificador(),
            aerovia.getOrigem().getCodigo(),
            aerovia.getDestino().getCodigo(),
            aerovia.getDistancia()
        );

        return aerovia;
    }

    private Aerovia mapear(java.sql.ResultSet rs)
            throws java.sql.SQLException {
        Aeroporto origem = aeroportos.buscarPorCodigo(
            rs.getString("origem_codigo")
        ).orElseThrow();

        Aeroporto destino = aeroportos.buscarPorCodigo(
            rs.getString("destino_codigo")
        ).orElseThrow();

        return new Aerovia(
            rs.getString("identificador"),
            origem,
            destino,
            rs.getDouble("distancia")
        );
    }
}
