package com.pas.planosvoo.adapter.out.http;

import com.pas.planosvoo.adapter.out.http.dto.AeroviaResponse;
import com.pas.planosvoo.application.exception.CadastroIndisponivelException;
import com.pas.planosvoo.application.port.out.cadastro.ConsultaAeroviaPort;
import com.pas.planosvoo.domain.exception.DominioException;
import com.pas.planosvoo.domain.model.Aerovia;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

@Component
public class ConsultaAeroviaHttpAdapter implements ConsultaAeroviaPort {

    private final CadastroProxy proxy;
    private final ConsultaAeroportoHttpAdapter aeroportos;

    public ConsultaAeroviaHttpAdapter(
            CadastroProxy proxy,
            ConsultaAeroportoHttpAdapter aeroportos) {
        this.proxy = proxy;
        this.aeroportos = aeroportos;
    }

    @Override
    public Optional<Aerovia> buscarPorIdentificador(String identificador) {
        try {
            return Optional.of(converter(proxy.buscarAerovia(identificador)));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (RestClientException | IllegalStateException e) {
            throw new CadastroIndisponivelException(
                    "Falha na consulta remota de aerovia.", e);
        }
    }

    @Override
    public List<Aerovia> listarTodas() {
        try {
            var resposta = proxy.listarAerovias();
            if (resposta == null) {
                throw new CadastroIndisponivelException(
                        "Resposta invalida do cadastro de aerovias.");
            }
            return resposta.stream().map(this::converter).toList();
        } catch (RestClientException | IllegalStateException e) {
            throw new CadastroIndisponivelException(
                    "Falha na listagem remota de aerovias.", e);
        }
    }

    @Override
    public boolean existePorIdentificador(String identificador) {
        return buscarPorIdentificador(identificador).isPresent();
    }

    private Aerovia converter(AeroviaResponse dto) {
        if (dto == null
                || dto.origemCodigo() == null
                || dto.origemCodigo().isBlank()
                || dto.destinoCodigo() == null
                || dto.destinoCodigo().isBlank()
                || !Double.isFinite(dto.distanciaKm())) {
            throw new CadastroIndisponivelException(
                    "Dados invalidos recebidos do cadastro de aerovias.");
        }

        var origem = aeroportos.buscarPorCodigo(dto.origemCodigo())
                .orElseThrow(() -> new CadastroIndisponivelException(
                        "Aeroporto de origem ausente no cadastro."));

        var destino = aeroportos.buscarPorCodigo(dto.destinoCodigo())
                .orElseThrow(() -> new CadastroIndisponivelException(
                        "Aeroporto de destino ausente no cadastro."));

        try {
            return new Aerovia(
                    dto.identificador(), origem, destino, dto.distanciaKm());
        } catch (DominioException e) {
            throw new CadastroIndisponivelException(
                    "Dados invalidos recebidos do cadastro de aerovias.", e);
        }
    }
}