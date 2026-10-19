
package planosvoo.adapters.in.web;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import planosvoo.application.ports.out.*;
import planosvoo.application.services.*;
import planosvoo.domain.model.*;

@RestController
@RequestMapping("/api/planos")
public class PlanoController {

    private final GerenciarPlanoService gerenciamento;
    private final ValidarPlanoService validacao;
    private final ConsultarDisponibilidadeService disponibilidade;
    private final AprovarPlanoService aprovacao;
    private final CancelarPlanoService cancelamento;

    private final PilotoRepositoryPort pilotos;
    private final AeronaveRepositoryPort aeronaves;
    private final AeroportoRepositoryPort aeroportos;
    private final AeroviaRepositoryPort aerovias;

    public PlanoController(
        GerenciarPlanoService gerenciamento,
        ValidarPlanoService validacao,
        ConsultarDisponibilidadeService disponibilidade,
        AprovarPlanoService aprovacao,
        CancelarPlanoService cancelamento,
        PilotoRepositoryPort pilotos,
        AeronaveRepositoryPort aeronaves,
        AeroportoRepositoryPort aeroportos,
        AeroviaRepositoryPort aerovias
    ) {
        this.gerenciamento = gerenciamento;
        this.validacao = validacao;
        this.disponibilidade = disponibilidade;
        this.aprovacao = aprovacao;
        this.cancelamento = cancelamento;
        this.pilotos = pilotos;
        this.aeronaves = aeronaves;
        this.aeroportos = aeroportos;
        this.aerovias = aerovias;
    }

    public record CriarPlanoRequest(
        Long pilotoId,
        String aeronavePrefixo,
        String origem,
        String destino,
        LocalDateTime partida
    ) {}

    public record TrechoRequest(
        String aerovia,
        int altitude,
        LocalDateTime entrada,
        TipoPassagem tipoPassagem,
        Integer vaga,
        Integer permanenciaMinutos
    ) {}

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> criar(
        @RequestBody CriarPlanoRequest request
    ) {
        PlanoDeVoo plano = gerenciamento.criar(
            null,
            buscarPiloto(request.pilotoId()),
            buscarAeronave(request.aeronavePrefixo()),
            buscarAeroporto(request.origem()),
            buscarAeroporto(request.destino()),
            request.partida()
        );

        return Map.of(
            "id", plano.getIdentificador(),
            "situacao", plano.getSituacao().name()
        );
    }

    @PutMapping("/{id}/trechos")
    public Map<String, Object> definirTrechos(
        @PathVariable Long id,
        @RequestBody List<TrechoRequest> requests
    ) {
        PlanoDeVoo plano = gerenciamento.consultar(id);

        List<Trecho> trechos = requests.stream()
            .map(request -> {
                Pouso pouso = null;

                if (request.tipoPassagem() == TipoPassagem.POUSO) {
                    if (request.vaga() == null
                            || request.permanenciaMinutos() == null) {
                        throw new IllegalArgumentException(
                            "Pouso exige vaga e permanenciaMinutos."
                        );
                    }

                    pouso = new Pouso(
                        request.vaga(),
                        request.permanenciaMinutos()
                    );
                }

                return new Trecho(
                    buscarAerovia(request.aerovia()),
                    request.altitude(),
                    request.entrada(),
                    request.tipoPassagem(),
                    pouso,
                    plano.getAeronave()
                );
            })
            .toList();

        PlanoDeVoo atualizado = gerenciamento.definirPercurso(
            id, trechos
        );

        return Map.of(
            "id", atualizado.getIdentificador(),
            "quantidadeTrechos", atualizado.getTrechos().size()
        );
    }

    @GetMapping("/{id}/validacao")
    public Map<String, Object> validar(@PathVariable Long id) {
        PlanoDeVoo plano = gerenciamento.consultar(id);

        List<String> erros = new java.util.ArrayList<>(
            validacao.validar(plano)
        );

        if (erros.isEmpty()) {
            erros.addAll(disponibilidade.verificarConflitos(plano));
        }

        return Map.of(
            "valido", erros.isEmpty(),
            "erros", erros
        );
    }

    @PostMapping("/{id}/aprovar")
    public Map<String, Object> aprovar(@PathVariable Long id) {
        aprovacao.aprovar(id);

        return Map.of(
            "id", id,
            "situacao", "APROVADO"
        );
    }

    @PostMapping("/{id}/cancelar")
    public Map<String, Object> cancelar(@PathVariable Long id) {
        cancelamento.cancelar(id, LocalDateTime.now());

        return Map.of(
            "id", id,
            "situacao", "CANCELADO"
        );
    }

    @PostMapping("/{id}/abandonar")
    public Map<String, Object> abandonar(@PathVariable Long id) {
        gerenciamento.abandonar(id);

        return Map.of(
            "id", id,
            "situacao", "ABANDONADO"
        );
    }

    private Piloto buscarPiloto(Long id) {
        return pilotos.buscarPorId(id).orElseThrow(
            () -> new IllegalArgumentException(
                "Piloto não encontrado: " + id
            )
        );
    }

    private Aeronave buscarAeronave(String prefixo) {
        return aeronaves.buscarPorPrefixo(prefixo).orElseThrow(
            () -> new IllegalArgumentException(
                "Aeronave não encontrada: " + prefixo
            )
        );
    }

    private Aeroporto buscarAeroporto(String codigo) {
        return aeroportos.buscarPorCodigo(codigo).orElseThrow(
            () -> new IllegalArgumentException(
                "Aeroporto não encontrado: " + codigo
            )
        );
    }

    private Aerovia buscarAerovia(String id) {
        return aerovias.buscarPorIdentificador(id).orElseThrow(
            () -> new IllegalArgumentException(
                "Aerovia não encontrada: " + id
            )
        );
    }
}
