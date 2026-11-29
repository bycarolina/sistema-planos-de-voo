package com.pas.cadastro.application.usecase;

import com.pas.cadastro.application.port.in.GerenciarAeroportoUseCase;
import com.pas.cadastro.application.port.out.persistence.AeroportoPersistencePort;
import com.pas.cadastro.domain.model.Aeroporto;
import com.pas.cadastro.domain.exception.DominioException;
import com.pas.cadastro.domain.exception.RecursoNaoEncontradoException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GerenciarAeroportoService implements GerenciarAeroportoUseCase {

    private final AeroportoPersistencePort aeroportoPort;

    public GerenciarAeroportoService(AeroportoPersistencePort aeroportoPort) {
        this.aeroportoPort = aeroportoPort;
    }

    @Override
    @Transactional
    public Aeroporto cadastrar(String codigo, String nome, int totalVagas) {
        String codigoNormalizado = codigo.trim().toUpperCase();
        if (aeroportoPort.existePorCodigo(codigoNormalizado)) {
            throw new DominioException("Ja existe um aeroporto cadastrado com o codigo: " + codigoNormalizado);
        }
        Aeroporto aeroporto = new Aeroporto(codigoNormalizado, nome, totalVagas);
        return aeroportoPort.salvar(aeroporto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Aeroporto> listarTodos() {
        return aeroportoPort.listarTodos();
    }

    @Override
    @Transactional(readOnly = true)
    public Aeroporto buscarPorCodigo(String codigo) {
        return aeroportoPort.buscarPorCodigo(codigo.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeroporto nao encontrado: " + codigo));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Integer> listarVagas(String codigo) {
        Aeroporto aeroporto = buscarPorCodigo(codigo);

        return java.util.stream.IntStream
                .rangeClosed(1, aeroporto.getTotalVagas())
                .boxed()
                .toList();
    }
}
