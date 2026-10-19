
package planosvoo.adapters.out.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import planosvoo.application.ports.out.AeronaveRepositoryPort;
import planosvoo.domain.model.*;

@Repository
public class AeronaveJdbcAdapter implements AeronaveRepositoryPort {

    private final JdbcTemplate jdbc;

    public AeronaveJdbcAdapter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Aeronave> buscarPorPrefixo(String prefixo) {
        return jdbc.query(
            "SELECT * FROM aeronave WHERE prefixo = ?",
            (rs, row) -> mapear(rs),
            prefixo
        ).stream().findFirst();
    }

    @Override
    public List<Aeronave> listarTodas() {
        return jdbc.query(
            "SELECT * FROM aeronave ORDER BY prefixo",
            (rs, row) -> mapear(rs)
        );
    }

    @Override
    public Aeronave salvar(Aeronave aeronave) {
        if (buscarPorPrefixo(aeronave.getPrefixo()).isPresent()) {
            throw new IllegalStateException(
                "Aeronave já cadastrada: " + aeronave.getPrefixo()
            );
        }

        String tipo;
        String manutencao = null;
        String companhia = null;
        Integer passageiros = null;
        Double toneladas = null;

        if (aeronave instanceof AeronaveParticular particular) {
            tipo = "PARTICULAR";
            manutencao = particular.getEmpresaManutencao();
        } else if (aeronave instanceof AeronavePassageiros comercial) {
            tipo = "PASSAGEIROS";
            companhia = comercial.getCompanhiaAerea();
            passageiros = comercial.getCapacidadePassageiros();
        } else if (aeronave instanceof AeronaveCarga carga) {
            tipo = "CARGA";
            companhia = carga.getCompanhiaAerea();
            toneladas = carga.getCapacidadeToneladas();
        } else {
            throw new IllegalArgumentException(
                "Tipo de aeronave não reconhecido."
            );
        }

        jdbc.update(
            "INSERT INTO aeronave "
                + "(prefixo, tipo, velocidade_cruzeiro, autonomia, "
                + "empresa_manutencao, companhia_aerea, "
                + "capacidade_passageiros, capacidade_toneladas) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
            aeronave.getPrefixo(),
            tipo,
            aeronave.getVelocidadeCruzeiro(),
            aeronave.getAutonomia(),
            manutencao,
            companhia,
            passageiros,
            toneladas
        );

        return aeronave;
    }

    private Aeronave mapear(java.sql.ResultSet rs)
            throws java.sql.SQLException {
        String prefixo = rs.getString("prefixo");
        double velocidade = rs.getDouble("velocidade_cruzeiro");
        double autonomia = rs.getDouble("autonomia");

        return switch (rs.getString("tipo")) {
            case "PARTICULAR" -> new AeronaveParticular(
                prefixo,
                velocidade,
                autonomia,
                rs.getString("empresa_manutencao")
            );

            case "PASSAGEIROS" -> new AeronavePassageiros(
                prefixo,
                velocidade,
                autonomia,
                rs.getString("companhia_aerea"),
                rs.getInt("capacidade_passageiros")
            );

            case "CARGA" -> new AeronaveCarga(
                prefixo,
                velocidade,
                autonomia,
                rs.getString("companhia_aerea"),
                rs.getDouble("capacidade_toneladas")
            );

            default -> throw new IllegalStateException(
                "Tipo de aeronave inválido no banco."
            );
        };
    }
}
