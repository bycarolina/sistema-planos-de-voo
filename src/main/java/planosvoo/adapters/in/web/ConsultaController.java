
package planosvoo.adapters.in.web;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import planosvoo.application.ports.out.AeronaveRepositoryPort;
import planosvoo.application.ports.out.AeroportoRepositoryPort;
import planosvoo.application.ports.out.AeroviaRepositoryPort;
import planosvoo.application.ports.out.PilotoRepositoryPort;
import planosvoo.application.ports.out.PlanoDeVooRepositoryPort;
import planosvoo.domain.model.*;
import java.util.NoSuchElementException;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api")
public class ConsultaController {

    private final PilotoRepositoryPort pilotos;
    private final AeronaveRepositoryPort aeronaves;
    private final AeroportoRepositoryPort aeroportos;
    private final AeroviaRepositoryPort aerovias;
    private final PlanoDeVooRepositoryPort planos;

    public ConsultaController(
            PilotoRepositoryPort pilotos,
            AeronaveRepositoryPort aeronaves,
            AeroportoRepositoryPort aeroportos,
            AeroviaRepositoryPort aerovias,
            PlanoDeVooRepositoryPort planos) {
        this.pilotos = pilotos;
        this.aeronaves = aeronaves;
        this.aeroportos = aeroportos;
        this.aerovias = aerovias;
        this.planos = planos;
    }

    @GetMapping("/pilotos")
    public List<Map<String, Object>> listarPilotos() {
        return pilotos.listarTodos().stream()
                .map(p -> Map.<String, Object>of(
                        "id", p.getIdentificador(),
                        "nome", p.getNome()))
                .toList();
    }

    @GetMapping("/aeroportos")
    public List<Map<String, Object>> listarAeroportos() {
        return aeroportos.listarTodos().stream()
                .map(a -> Map.<String, Object>of(
                        "codigo", a.getCodigo(),
                        "nome", a.getNome(),
                        "quantidadeVagas", a.getQuantidadeVagas()))
                .toList();
    }

    @GetMapping("/aerovias")
    public List<Map<String, Object>> listarAerovias() {
        return aerovias.listarTodas().stream()
                .map(a -> Map.<String, Object>of(
                        "identificador", a.getIdentificador(),
                        "origem", a.getOrigem().getCodigo(),
                        "destino", a.getDestino().getCodigo(),
                        "distancia", a.getDistancia()))
                .toList();
    }

    @GetMapping("/aeronaves")
    public List<Map<String, Object>> listarAeronaves() {
        return aeronaves.listarTodas().stream()
                .map(a -> Map.<String, Object>of(
                        "prefixo", a.getPrefixo(),
                        "tipo", a.getClass().getSimpleName(),
                        "velocidadeCruzeiro", a.getVelocidadeCruzeiro(),
                        "autonomia", a.getAutonomia()))
                .toList();
    }

    @GetMapping("/planos")
    public List<Map<String, Object>> listarPlanos(
            @RequestParam(required = false) String situacao) {
        return planos.listarTodos().stream()
                .filter(plano -> {
                    if (situacao == null || situacao.isBlank()) {
                        return true;
                    }

                    SituacaoPlano situacaoSolicitada;

                    try {
                        situacaoSolicitada = SituacaoPlano.valueOf(
                                situacao.trim().toUpperCase());
                    } catch (IllegalArgumentException e) {
                        throw new IllegalArgumentException(
                                "Situação inválida: " + situacao);
                    }

                    return plano.getSituacao() == situacaoSolicitada;
                })
                .map(this::resumirPlano)
                .toList();
    }

    @GetMapping("/planos/{id}")
    public Map<String, Object> consultarPlano(
            @PathVariable Long id) {
        PlanoDeVoo plano = planos.buscarPorId(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Plano não encontrado: " + id));

        return Map.of(
                "plano", resumirPlano(plano),
                "trechos", plano.getTrechos().stream()
                        .map(t -> Map.<String, Object>of(
                                "aerovia", t.getAerovia().getIdentificador(),
                                "altitude", t.getAltitude(),
                                "entrada", t.getHorarioEntrada().toString(),
                                "chegada", t.getHorarioChegada().toString(),
                                "tipoPassagem", t.getTipoPassagem().name()))
                        .toList());
    }

    private Map<String, Object> resumirPlano(PlanoDeVoo plano) {
        return Map.of(
                "id", plano.getIdentificador(),
                "piloto", plano.getPiloto().getNome(),
                "aeronave", plano.getAeronave().getPrefixo(),
                "origem", plano.getOrigem().getCodigo(),
                "destino", plano.getDestino().getCodigo(),
                "partida", plano.getDataHoraPartida().toString(),
                "situacao", plano.getSituacao().name(),
                "quantidadeTrechos", plano.getTrechos().size());
    }
}
