
package planosvoo.adapters.in.web;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import planosvoo.application.ports.out.AeroportoRepositoryPort;
import planosvoo.application.ports.out.AeroviaRepositoryPort;
import planosvoo.application.services.ConsultarDisponibilidadeService;
import planosvoo.domain.model.Aeroporto;

@RestController
@RequestMapping("/api/disponibilidade")
public class DisponibilidadeController {

    private final ConsultarDisponibilidadeService disponibilidade;
    private final AeroportoRepositoryPort aeroportos;
    private final AeroviaRepositoryPort aerovias;

    public DisponibilidadeController(
            ConsultarDisponibilidadeService disponibilidade,
            AeroportoRepositoryPort aeroportos,
            AeroviaRepositoryPort aerovias) {

        this.disponibilidade = disponibilidade;
        this.aeroportos = aeroportos;
        this.aerovias = aerovias;
    }

    @GetMapping("/aerovias")
    public Map<String, Object> consultarAerovia(
            @RequestParam String aerovia,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime inicio,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime fim) {

        validarPeriodo(inicio, fim);

        if (aerovia == null || aerovia.isBlank()) {
            throw new IllegalArgumentException(
                    "O identificador da aerovia é obrigatório.");
        }

        aerovias.buscarPorIdentificador(aerovia)
                .orElseThrow(() -> new NoSuchElementException(
                        "Aerovia não encontrada: " + aerovia));

        List<Integer> altitudesDisponiveis = new ArrayList<>();
        List<Integer> altitudesOcupadas = new ArrayList<>();

        for (int altitude = 25000; altitude <= 35000; altitude += 1000) {
            if (disponibilidade.aeroviaDisponivel(
                    aerovia, altitude, inicio, fim)) {
                altitudesDisponiveis.add(altitude);
            } else {
                altitudesOcupadas.add(altitude);
            }
        }

        return Map.of(
                "aerovia", aerovia,
                "inicio", inicio,
                "fim", fim,
                "altitudesDisponiveis", altitudesDisponiveis,
                "altitudesOcupadas", altitudesOcupadas
        );
    }

    @GetMapping("/vagas")
    public Map<String, Object> consultarVagas(
            @RequestParam String aeroporto,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime inicio,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime fim) {

        validarPeriodo(inicio, fim);

        if (aeroporto == null || aeroporto.isBlank()) {
            throw new IllegalArgumentException(
                    "O código do aeroporto é obrigatório.");
        }

        Aeroporto aeroportoCadastrado = aeroportos
                .buscarPorCodigo(aeroporto)
                .orElseThrow(() -> new NoSuchElementException(
                        "Aeroporto não encontrado: " + aeroporto));

        List<Integer> vagasDisponiveis = new ArrayList<>();
        List<Integer> vagasOcupadas = new ArrayList<>();

        for (int vaga = 1;
                vaga <= aeroportoCadastrado.getQuantidadeVagas();
                vaga++) {

            if (disponibilidade.vagaDisponivel(
                    aeroporto, vaga, inicio, fim)) {
                vagasDisponiveis.add(vaga);
            } else {
                vagasOcupadas.add(vaga);
            }
        }

        return Map.of(
                "aeroporto", aeroporto,
                "quantidadeVagas", aeroportoCadastrado.getQuantidadeVagas(),
                "inicio", inicio,
                "fim", fim,
                "vagasDisponiveis", vagasDisponiveis,
                "vagasOcupadas", vagasOcupadas
        );
    }

    private void validarPeriodo(
            LocalDateTime inicio,
            LocalDateTime fim) {

        if (inicio == null || fim == null || !fim.isAfter(inicio)) {
            throw new IllegalArgumentException(
                    "O fim deve ser posterior ao início.");
        }
    }
}
