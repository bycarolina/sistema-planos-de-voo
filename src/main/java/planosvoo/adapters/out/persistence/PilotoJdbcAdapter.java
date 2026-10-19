
package planosvoo.adapters.out.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import planosvoo.application.ports.out.PilotoRepositoryPort;
import planosvoo.domain.model.Piloto;

@Repository
public class PilotoJdbcAdapter implements PilotoRepositoryPort {

    private final JdbcTemplate jdbc;

    public PilotoJdbcAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Piloto> buscarPorId(Long id) {
        return jdbc.query(
            "SELECT id, nome FROM piloto WHERE id = ?",
            (rs, row) -> new Piloto(
                rs.getLong("id"),
                rs.getString("nome")
            ),
            id
        ).stream().findFirst();
    }

    @Override
    public List<Piloto> listarTodos() {
        return jdbc.query(
            "SELECT id, nome FROM piloto ORDER BY id",
            (rs, row) -> new Piloto(
                rs.getLong("id"),
                rs.getString("nome")
            )
        );
    }

    @Override
    public Piloto salvar(Piloto piloto) {
        if (piloto.getIdentificador() == null) {
            org.springframework.jdbc.support.KeyHolder chave =
                new org.springframework.jdbc.support.GeneratedKeyHolder();

            jdbc.update(conexao -> {
                var ps = conexao.prepareStatement(
                    "INSERT INTO piloto (nome) VALUES (?)",
                    new String[]{"id"}
                );
                ps.setString(1, piloto.getNome());
                return ps;
            }, chave);

            return new Piloto(
                chave.getKey().longValue(),
                piloto.getNome()
            );
        }

        int alterados = jdbc.update(
            "UPDATE piloto SET nome = ? WHERE id = ?",
            piloto.getNome(),
            piloto.getIdentificador()
        );

        if (alterados == 0) {
            throw new IllegalArgumentException(
                "Piloto não encontrado: " + piloto.getIdentificador()
            );
        }

        return piloto;
    }
}
