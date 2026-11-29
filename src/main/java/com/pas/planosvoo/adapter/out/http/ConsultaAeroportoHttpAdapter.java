package com.pas.planosvoo.adapter.out.http;

import com.pas.planosvoo.adapter.out.http.dto.AeroportoResponse;
import com.pas.planosvoo.application.exception.CadastroIndisponivelException;
import com.pas.planosvoo.application.port.out.cadastro.ConsultaAeroportoPort;
import com.pas.planosvoo.domain.exception.DominioException;
import com.pas.planosvoo.domain.model.Aeroporto;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

@Component
public class ConsultaAeroportoHttpAdapter implements ConsultaAeroportoPort {

    private final CadastroProxy proxy;

    public ConsultaAeroportoHttpAdapter(CadastroProxy proxy) {
        this.proxy = proxy;
    }

    @Override
    public Optional<Aeroporto> buscarPorCodigo(String codigo) {
        try {
            return Optional.of(converter(proxy.buscarAeroporto(codigo)));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (RestClientException | IllegalStateException e) {
            throw new CadastroIndisponivelException(
                    "Falha na consulta remota de aeroporto.", e);
        }
    }

    @Override
    public List<Aeroporto> listarTodos() {
        try {
            var resposta = proxy.listarAeroportos();
            if (resposta == null) {
                throw new CadastroIndisponivelException(
                        "Resposta invalida do cadastro de aeroportos.");
            }
            return resposta.stream().map(this::converter).toList();
        } catch (RestClientException | IllegalStateException e) {
            throw new CadastroIndisponivelException(
                    "Falha na listagem remota de aeroportos.", e);
        }
    }

    @Override
    public boolean existePorCodigo(String codigo) {
        return buscarPorCodigo(codigo).isPresent();
    }

    private Aeroporto converter(AeroportoResponse dto) {
        if (dto == null) {
            throw new CadastroIndisponivelException(
                    "Resposta vazia do cadastro de aeroportos.");
        }

        try {
            return new Aeroporto(
                    dto.codigo(), dto.nome(), dto.totalVagas());
        } catch (DominioException e) {
            throw new CadastroIndisponivelException(
                    "Dados invalidos recebidos do cadastro de aeroportos.", e);
        }
    }
}