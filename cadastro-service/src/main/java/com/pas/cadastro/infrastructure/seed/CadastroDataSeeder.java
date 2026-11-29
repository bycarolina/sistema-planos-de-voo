package com.pas.cadastro.infrastructure.seed;

import com.pas.cadastro.application.port.in.GerenciarAeroportoUseCase;
import com.pas.cadastro.application.port.in.GerenciarAeroviaUseCase;
import com.pas.cadastro.application.port.out.persistence.AeroportoPersistencePort;
import com.pas.cadastro.application.port.out.persistence.AeroviaPersistencePort;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("demo")
public class CadastroDataSeeder implements CommandLineRunner {

    private final AeroportoPersistencePort aeroportoPort;
    private final AeroviaPersistencePort aeroviaPort;
    private final GerenciarAeroportoUseCase aeroportoUseCase;
    private final GerenciarAeroviaUseCase aeroviaUseCase;

    public CadastroDataSeeder(
            AeroportoPersistencePort aeroportoPort,
            AeroviaPersistencePort aeroviaPort,
            GerenciarAeroportoUseCase aeroportoUseCase,
            GerenciarAeroviaUseCase aeroviaUseCase) {
        this.aeroportoPort = aeroportoPort;
        this.aeroviaPort = aeroviaPort;
        this.aeroportoUseCase = aeroportoUseCase;
        this.aeroviaUseCase = aeroviaUseCase;
    }

    @Override
    public void run(String... args) {
        cadastrarAeroporto("POA", "Aeroporto Internacional Salgado Filho - Porto Alegre", 41);
        cadastrarAeroporto("FLN", "Aeroporto Internacional de Florianópolis/Hercílio Luz", 16);
        cadastrarAeroporto("CWB", "Aeroporto Internacional Afonso Pena - Curitiba", 26);
        cadastrarAeroporto("GRU", "Aeroporto Internacional de São Paulo/Guarulhos", 115);

        cadastrarAerovia("R1", "POA", "FLN", 363);
        cadastrarAerovia("R2", "POA", "GRU", 865);
        cadastrarAerovia("R3", "GRU", "POA", 865);
        cadastrarAerovia("R4", "FLN", "CWB", 245);
        cadastrarAerovia("R5", "CWB", "FLN", 245);
        cadastrarAerovia("R6", "CWB", "GRU", 360);
        cadastrarAerovia("R7", "GRU", "CWB", 360);
        cadastrarAerovia("R8", "FLN", "POA", 363);
    }

    private void cadastrarAeroporto(String codigo, String nome, int vagas) {
        if (!aeroportoPort.existePorCodigo(codigo)) {
            aeroportoUseCase.cadastrar(codigo, nome, vagas);
        }
    }

    private void cadastrarAerovia(
            String id, String origem, String destino, double distancia) {
        if (!aeroviaPort.existePorIdentificador(id)) {
            aeroviaUseCase.cadastrar(id, origem, destino, distancia);
        }
    }
}