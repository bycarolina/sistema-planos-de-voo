
package planosvoo.adapters.in.web;

import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import planosvoo.application.ports.out.AeroportoRepositoryPort;
import planosvoo.application.ports.out.AeroviaRepositoryPort;
import planosvoo.application.ports.out.PilotoRepositoryPort;
import planosvoo.domain.model.Aeroporto;
import planosvoo.domain.model.Aerovia;
import planosvoo.domain.model.Piloto;
import planosvoo.application.ports.out.AeronaveRepositoryPort;
import planosvoo.domain.model.Aeronave;
import planosvoo.domain.model.AeronaveParticular;
import planosvoo.domain.model.AeronavePassageiros;
import planosvoo.domain.model.AeronaveCarga;

@RestController
@RequestMapping("/api")
public class CadastroController {

        private final AeroportoRepositoryPort aeroportos;
        private final AeroviaRepositoryPort aerovias;
        private final PilotoRepositoryPort pilotos;
        private final AeronaveRepositoryPort aeronaves;

        public CadastroController(
                        AeroportoRepositoryPort aeroportos,
                        AeroviaRepositoryPort aerovias,
                        PilotoRepositoryPort pilotos,
                        AeronaveRepositoryPort aeronaves) {

                this.aeroportos = aeroportos;
                this.aerovias = aerovias;
                this.pilotos = pilotos;
                this.aeronaves = aeronaves;
        }

        public record NovoAeroporto(
                        String codigo,
                        String nome,
                        int quantidadeVagas) {
        }

        public record NovaAerovia(
                        String identificador,
                        String origem,
                        String destino,
                        double distancia) {
        }

        public record NovoPiloto(
                        String nome) {
        }

        public record NovaAeronave(
                        String prefixo,
                        String tipo,
                        double velocidadeCruzeiro,
                        double autonomia,
                        String empresaManutencao,
                        String companhiaAerea,
                        Integer capacidadePassageiros,
                        Double capacidadeToneladas) {
        }

        @PostMapping("/aeronaves")
        @ResponseStatus(HttpStatus.CREATED)
        public Map<String, Object> cadastrarAeronave(
                        @RequestBody NovaAeronave dados) {

                if (dados.tipo() == null || dados.tipo().isBlank()) {
                        throw new IllegalArgumentException(
                                        "O tipo da aeronave é obrigatório.");
                }

                Aeronave aeronave;

                switch (dados.tipo().trim().toUpperCase()) {

                        case "PARTICULAR" -> aeronave = new AeronaveParticular(
                                        dados.prefixo(),
                                        dados.velocidadeCruzeiro(),
                                        dados.autonomia(),
                                        dados.empresaManutencao());

                        case "PASSAGEIROS" -> aeronave = new AeronavePassageiros(
                                        dados.prefixo(),
                                        dados.velocidadeCruzeiro(),
                                        dados.autonomia(),
                                        dados.companhiaAerea(),
                                        dados.capacidadePassageiros() == null
                                                        ? 0
                                                        : dados.capacidadePassageiros());

                        case "CARGA" -> aeronave = new AeronaveCarga(
                                        dados.prefixo(),
                                        dados.velocidadeCruzeiro(),
                                        dados.autonomia(),
                                        dados.companhiaAerea(),
                                        dados.capacidadeToneladas() == null
                                                        ? 0
                                                        : dados.capacidadeToneladas());

                        default -> throw new IllegalArgumentException(
                                        "Tipo de aeronave inválido: " + dados.tipo());
                }

                Aeronave salva = aeronaves.salvar(aeronave);

                return Map.of(
                                "prefixo", salva.getPrefixo(),
                                "tipo", dados.tipo().trim().toUpperCase(),
                                "velocidadeCruzeiro", salva.getVelocidadeCruzeiro(),
                                "autonomia", salva.getAutonomia());
        }

        @PostMapping("/aeroportos")
        @ResponseStatus(HttpStatus.CREATED)
        public Map<String, Object> cadastrarAeroporto(
                        @RequestBody NovoAeroporto dados) {

                Aeroporto aeroporto = new Aeroporto(
                                dados.codigo(),
                                dados.nome(),
                                dados.quantidadeVagas());

                if (aeroportos.buscarPorCodigo(aeroporto.getCodigo()).isPresent()) {
                        throw new IllegalStateException(
                                        "Aeroporto já cadastrado: " + aeroporto.getCodigo());
                }

                Aeroporto salvo = aeroportos.salvar(aeroporto);

                return Map.of(
                                "codigo", salvo.getCodigo(),
                                "nome", salvo.getNome(),
                                "quantidadeVagas", salvo.getQuantidadeVagas());
        }

        @PostMapping("/aerovias")
        @ResponseStatus(HttpStatus.CREATED)
        public Map<String, Object> cadastrarAerovia(
                        @RequestBody NovaAerovia dados) {

                if (dados.identificador() == null
                                || dados.identificador().isBlank()) {
                        throw new IllegalArgumentException(
                                        "O identificador da aerovia é obrigatório.");
                }

                if (aerovias.buscarPorIdentificador(
                                dados.identificador()).isPresent()) {
                        throw new IllegalStateException(
                                        "Aerovia já cadastrada: " + dados.identificador());
                }

                Aeroporto origem = aeroportos.buscarPorCodigo(dados.origem())
                                .orElseThrow(() -> new NoSuchElementException(
                                                "Aeroporto de origem não encontrado: "
                                                                + dados.origem()));

                Aeroporto destino = aeroportos.buscarPorCodigo(dados.destino())
                                .orElseThrow(() -> new NoSuchElementException(
                                                "Aeroporto de destino não encontrado: "
                                                                + dados.destino()));

                Aerovia aerovia = new Aerovia(
                                dados.identificador(),
                                origem,
                                destino,
                                dados.distancia());

                Aerovia salva = aerovias.salvar(aerovia);

                return Map.of(
                                "identificador", salva.getIdentificador(),
                                "origem", salva.getOrigem().getCodigo(),
                                "destino", salva.getDestino().getCodigo(),
                                "distancia", salva.getDistancia());
        }

        @PostMapping("/pilotos")
        @ResponseStatus(HttpStatus.CREATED)
        public Map<String, Object> cadastrarPiloto(
                        @RequestBody NovoPiloto dados) {

                Piloto piloto = new Piloto(
                                null,
                                dados.nome());

                Piloto salvo = pilotos.salvar(piloto);

                return Map.of(
                                "id", salvo.getIdentificador(),
                                "nome", salvo.getNome());
        }
}
