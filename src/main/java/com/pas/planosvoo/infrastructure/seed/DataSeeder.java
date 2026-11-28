package com.pas.planosvoo.infrastructure.seed;

import com.pas.planosvoo.application.dto.CadastrarAeronaveCommand;
import com.pas.planosvoo.application.dto.TrechoInput;
import com.pas.planosvoo.application.port.in.*;
import com.pas.planosvoo.application.port.out.persistence.AeroportoPersistencePort;
import com.pas.planosvoo.domain.model.PlanoVoo;
import com.pas.planosvoo.domain.enums.TipoPassagem;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;

@Component
@Profile("demo")
@Order(2)
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    public static final LocalDate DATA_REFERENCIA = LocalDate.of(2026, 12, 15);

    private final AeroportoPersistencePort aeroportoPort;
    private final GerenciarAeroportoUseCase aeroportoUseCase;
    private final GerenciarAeroviaUseCase aeroviaUseCase;
    private final GerenciarPilotoUseCase pilotoUseCase;
    private final GerenciarAeronaveUseCase aeronaveUseCase;
    private final CriarPlanoVooUseCase criarPlanoUseCase;
    private final DefinirPercursoUseCase definirPercursoUseCase;
    private final AprovarPlanoVooUseCase aprovarPlanoUseCase;
    private final CancelarPlanoVooUseCase cancelarPlanoUseCase;

    public DataSeeder(AeroportoPersistencePort aeroportoPort,
                      GerenciarAeroportoUseCase aeroportoUseCase,
                      GerenciarAeroviaUseCase aeroviaUseCase,
                      GerenciarPilotoUseCase pilotoUseCase,
                      GerenciarAeronaveUseCase aeronaveUseCase,
                      CriarPlanoVooUseCase criarPlanoUseCase,
                      DefinirPercursoUseCase definirPercursoUseCase,
                      AprovarPlanoVooUseCase aprovarPlanoUseCase,
                      CancelarPlanoVooUseCase cancelarPlanoUseCase) {
        this.aeroportoPort = aeroportoPort;
        this.aeroportoUseCase = aeroportoUseCase;
        this.aeroviaUseCase = aeroviaUseCase;
        this.pilotoUseCase = pilotoUseCase;
        this.aeronaveUseCase = aeronaveUseCase;
        this.criarPlanoUseCase = criarPlanoUseCase;
        this.definirPercursoUseCase = definirPercursoUseCase;
        this.aprovarPlanoUseCase = aprovarPlanoUseCase;
        this.cancelarPlanoUseCase = cancelarPlanoUseCase;
    }

    @Override
    public void run(String... args) {
        if (!aeroportoPort.listarTodos().isEmpty()) {
            log.info("Base de dados já inicializada. Ignorando carga inicial.");
            return;
        }

        log.info("Iniciando carga de dados inicial. Data de referência: {}", DATA_REFERENCIA);

        // 1. Aeroportos iniciais
        aeroportoUseCase.cadastrar("POA", "Aeroporto Internacional Salgado Filho - Porto Alegre", 41);
        aeroportoUseCase.cadastrar("FLN", "Aeroporto Internacional de Florianópolis/Hercílio Luz", 16);
        aeroportoUseCase.cadastrar("CWB", "Aeroporto Internacional Afonso Pena - Curitiba", 26);
        aeroportoUseCase.cadastrar("GRU", "Aeroporto Internacional de São Paulo/Guarulhos", 115);

        // 2. Aerovias iniciais
        aeroviaUseCase.cadastrar("R1", "POA", "FLN", 363);
        aeroviaUseCase.cadastrar("R2", "POA", "GRU", 865);
        aeroviaUseCase.cadastrar("R3", "GRU", "POA", 865);
        aeroviaUseCase.cadastrar("R4", "FLN", "CWB", 245);
        aeroviaUseCase.cadastrar("R5", "CWB", "FLN", 245);
        aeroviaUseCase.cadastrar("R6", "CWB", "GRU", 360);
        aeroviaUseCase.cadastrar("R7", "GRU", "CWB", 360);
        aeroviaUseCase.cadastrar("R8", "FLN", "POA", 363);

        // 3. Pilotos
        pilotoUseCase.cadastrar("PIL-001", "Comandante Helena Silva");
        pilotoUseCase.cadastrar("PIL-002", "Comandante Rafael Costa");
        pilotoUseCase.cadastrar("PIL-003", "Comandante Mariana Souza");

        // 4. Aeronaves das 3 categorias
        aeronaveUseCase.cadastrar(new CadastrarAeronaveCommand(
                "PT-ABC", "PARTICULAR", 400.0, 1200.0, "AeroManutenção Sul Ltda", null, null, null));
        aeronaveUseCase.cadastrar(new CadastrarAeronaveCommand(
                "PR-PAX", "COMERCIAL_PASSAGEIROS", 800.0, 3000.0, null, "VoeBrasil Linhas Aéreas", 180, null));
        aeronaveUseCase.cadastrar(new CadastrarAeronaveCommand(
                "PR-CRG", "COMERCIAL_CARGA", 750.0, 2500.0, null, "CargoSul Express", null, 45.5));

        // 5. Planos APROVADOS na DATA_REFERENCIA (2026-12-15) ocupando 6 das 8 aerovias (75% >= 60%): R1, R4, R3, R6, R7, R2

        // Plano Aprovado 1 (Carga): POA -> R1 -> FLN (sobrevoo) -> R4 -> CWB (pouso vaga 1)
        LocalDateTime partida1 = DATA_REFERENCIA.atTime(1, 0, 0);
        PlanoVoo p1 = criarPlanoUseCase.executar("operador1", "PIL-001", "PR-CRG", "POA", "CWB", partida1);
        p1 = definirPercursoUseCase.executar("operador1", p1.getId(), List.of(
                new TrechoInput("R1", 29000, partida1, TipoPassagem.SOBREVOO, null, 0),
                new TrechoInput("R4", 29000, partida1.plusSeconds(1742), TipoPassagem.POUSO, 1, 60)
        ));
        aprovarPlanoUseCase.executar("operador1", p1.getId());

        // Plano Aprovado 2 (Passageiros): GRU -> R3 -> POA (pouso vaga 1)
        LocalDateTime partida2 = DATA_REFERENCIA.atTime(10, 0, 0);
        PlanoVoo p2 = criarPlanoUseCase.executar("operador1", "PIL-002", "PR-PAX", "GRU", "POA", partida2);
        p2 = definirPercursoUseCase.executar("operador1", p2.getId(), List.of(
                new TrechoInput("R3", 30000, partida2, TipoPassagem.POUSO, 1, 90)
        ));
        aprovarPlanoUseCase.executar("operador1", p2.getId());

        // Plano Aprovado 3 (Particular): CWB -> R6 -> GRU (pouso vaga 1, 30m) -> R7 -> CWB (pouso vaga 2)
        LocalDateTime partida3 = DATA_REFERENCIA.atTime(14, 0, 0);
        PlanoVoo p3 = criarPlanoUseCase.executar("operador1", "PIL-003", "PT-ABC", "CWB", "CWB", partida3);
        p3 = definirPercursoUseCase.executar("operador1", p3.getId(), List.of(
                new TrechoInput("R6", 26000, partida3, TipoPassagem.POUSO, 1, 30),
                new TrechoInput("R7", 26000, partida3.plusSeconds(3240).plusMinutes(30), TipoPassagem.POUSO, 2, 60)
        ));
        aprovarPlanoUseCase.executar("operador1", p3.getId());

        // Plano Aprovado 4 (Passageiros): POA -> R2 -> GRU (pouso vaga 2)
        LocalDateTime partida4 = DATA_REFERENCIA.atTime(18, 0, 0);
        PlanoVoo p4 = criarPlanoUseCase.executar("operador1", "PIL-001", "PR-PAX", "POA", "GRU", partida4);
        p4 = definirPercursoUseCase.executar("operador1", p4.getId(), List.of(
                new TrechoInput("R2", 32000, partida4, TipoPassagem.POUSO, 2, 60)
        ));
        aprovarPlanoUseCase.executar("operador1", p4.getId());

        // 6. Plano APROVADO no passado (para demonstrar que não pode ser cancelado)
        LocalDateTime partidaPassada = LocalDateTime.of(2026, 1, 10, 9, 0, 0);
        PlanoVoo pPassado = criarPlanoUseCase.executar("operador1", "PIL-002", "PR-PAX", "POA", "GRU", partidaPassada);
        pPassado = definirPercursoUseCase.executar("operador1", pPassado.getId(), List.of(
                new TrechoInput("R2", 31000, partidaPassada, TipoPassagem.POUSO, 5, 45)
        ));
        aprovarPlanoUseCase.executar("operador1", pPassado.getId());

        // 7. Plano EM_EDICAO pronto para testes na DATA_REFERENCIA
        LocalDateTime partidaEdicao = DATA_REFERENCIA.atTime(12, 0, 0);
        PlanoVoo pEdicao = criarPlanoUseCase.executar("operador1", "PIL-003", "PT-ABC", "FLN", "POA", partidaEdicao);
        definirPercursoUseCase.executar("operador1", pEdicao.getId(), List.of(
                new TrechoInput("R8", 25000, partidaEdicao, TipoPassagem.POUSO, 3, 40)
        ));

        // 8. Plano CANCELADO
        LocalDateTime partidaCancelada = DATA_REFERENCIA.plusDays(1).atTime(15, 0, 0);
        PlanoVoo pCancelado = criarPlanoUseCase.executar("operador1", "PIL-001", "PR-PAX", "CWB", "FLN", partidaCancelada);
        pCancelado = definirPercursoUseCase.executar("operador1", pCancelado.getId(), List.of(
                new TrechoInput("R5", 28000, partidaCancelada, TipoPassagem.POUSO, 2, 30)
        ));
        aprovarPlanoUseCase.executar("operador1", pCancelado.getId());
        cancelarPlanoUseCase.executar("operador1", pCancelado.getId());

        log.info("Carga inicial concluída com sucesso! Aerovias ocupadas em {}: R1, R2, R3, R4, R6, R7 (6/8 = 75%).", DATA_REFERENCIA);
    }
}
