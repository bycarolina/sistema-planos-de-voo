package com.pas.planosvoo.application.usecase;

import com.pas.planosvoo.application.dto.CadastrarAeronaveCommand;
import com.pas.planosvoo.application.port.in.GerenciarAeronaveUseCase;
import com.pas.planosvoo.application.port.out.persistence.AeronavePersistencePort;
import com.pas.planosvoo.domain.model.Aeronave;
import com.pas.planosvoo.domain.model.AeronaveComercialCarga;
import com.pas.planosvoo.domain.model.AeronaveComercialPassageiros;
import com.pas.planosvoo.domain.model.AeronaveParticular;
import com.pas.planosvoo.domain.exception.DominioException;
import com.pas.planosvoo.domain.exception.RecursoNaoEncontradoException;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GerenciarAeronaveService implements GerenciarAeronaveUseCase {

    private final AeronavePersistencePort aeronavePort;

    public GerenciarAeronaveService(AeronavePersistencePort aeronavePort) {
        this.aeronavePort = aeronavePort;
    }

    @Override
    @Transactional
    public Aeronave cadastrar(CadastrarAeronaveCommand command) {
        Objects.requireNonNull(command, "Os dados da aeronave sao obrigatorios.");
        if (command.prefixo() == null || command.prefixo().isBlank()) {
            throw new DominioException("O prefixo da aeronave e obrigatorio.");
        }
        if (command.categoria() == null || command.categoria().isBlank()) {
            throw new DominioException("A categoria da aeronave e obrigatoria.");
        }

        String prefixoNormalizado = command.prefixo().trim().toUpperCase();
        if (aeronavePort.existePorPrefixo(prefixoNormalizado)) {
            throw new DominioException("Ja existe uma aeronave cadastrada com o prefixo: " + prefixoNormalizado);
        }

        String categoriaNormalizada = command.categoria().trim().toUpperCase();
        Aeronave aeronave = switch (categoriaNormalizada) {
            case "PARTICULAR" -> new AeronaveParticular(
                    prefixoNormalizado,
                    command.velocidadeCruzeiroKmh(),
                    command.autonomiaNominalKm(),
                    command.empresaManutencao()
            );
            case "COMERCIAL_PASSAGEIROS" -> {
                if (command.capacidadePassageiros() == null) {
                    throw new DominioException("A capacidade de passageiros e obrigatoria para aeronave comercial de passageiros.");
                }
                yield new AeronaveComercialPassageiros(
                        prefixoNormalizado,
                        command.velocidadeCruzeiroKmh(),
                        command.autonomiaNominalKm(),
                        command.companhiaAerea(),
                        command.capacidadePassageiros()
                );
            }
            case "COMERCIAL_CARGA" -> {
                if (command.capacidadeCargaToneladas() == null) {
                    throw new DominioException("A capacidade de carga em toneladas e obrigatoria para aeronave comercial de carga.");
                }
                yield new AeronaveComercialCarga(
                        prefixoNormalizado,
                        command.velocidadeCruzeiroKmh(),
                        command.autonomiaNominalKm(),
                        command.companhiaAerea(),
                        command.capacidadeCargaToneladas()
                );
            }
            default -> throw new DominioException("Categoria invalida: " + command.categoria()
                    + ". Valores aceitos: PARTICULAR, COMERCIAL_PASSAGEIROS, COMERCIAL_CARGA.");
        };

        return aeronavePort.salvar(aeronave);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Aeronave> listarTodas() {
        return aeronavePort.listarTodas();
    }

    @Override
    @Transactional(readOnly = true)
    public Aeronave buscarPorPrefixo(String prefixo) {
        return aeronavePort.buscarPorPrefixo(prefixo.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeronave nao encontrada: " + prefixo));
    }
}
