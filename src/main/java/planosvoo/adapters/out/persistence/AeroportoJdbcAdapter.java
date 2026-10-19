
package planosvoo.adapters.out.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import planosvoo.application.ports.out.AeroportoRepositoryPort;
import planosvoo.domain.model.Aeroporto;

@Repository
public class AeroportoJdbcAdapter implements AeroportoRepositoryPort {

    private final JdbcTemplate jdbc;

    public AeroportoJdbcAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Aeroporto> buscarPorCodigo(String codigo) {
        return jdbc.query(
            "SELECT * FROM aeroporto WHERE codigo = ?",
            (rs, row) -> mapear(rs),
            codigo
        ).stream().findFirst();
    }

    @Override
    public List<Aeroporto> listarTodos() {
        return jdbc.query(
            "SELECT * FROM aeroporto ORDER BY codigo",
            (rs, row) -> mapear(rs)
        );
    }

    @Override
    public Aeroporto salvar(Aeroporto aeroporto) {
        if (buscarPorCodigo(aeroporto.getCodigo()).isPresent()) {
            throw new IllegalStateException(
                "Aeroporto já cadastrado: " + aeroporto.getCodigo()
            );
        }

        jdbc.update(
            "INSERT INTO aeroporto "
                + "(codigo, nome, quantidade_vagas) VALUES (?, ?, ?)",
            aeroporto.getCodigo(),
            aeroporto.getNome(),
            aeroporto.getQuantidadeVagas()
        );

        return aeroporto;
    }

    private Aeroporto mapear(java.sql.ResultSet rs)
            throws java.sql.SQLException {
        return new Aeroporto(
            rs.getString("codigo"),
            rs.getString("nome"),
            rs.getInt("quantidade_vagas")
        );
    }
}
