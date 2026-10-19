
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

@RestController
@RequestMapping("/api")
public class CadastroController {

        private final AeroportoRepositoryPort aeroportos;
        private final AeroviaRepositoryPort aerovias;
        private final PilotoRepositoryPort pilotos;

        public CadastroController(
                        AeroportoRepositoryPort aeroportos,
                        AeroviaRepositoryPort aerovias,
                        PilotoRepositoryPort pilotos) {

                this.aeroportos = aeroportos;
                this.aerovias = aerovias;
                this.pilotos = pilotos;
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
