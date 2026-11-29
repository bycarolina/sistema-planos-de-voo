package com.pas.cadastro.application.usecase;

import com.pas.cadastro.application.port.in.GerenciarAeroviaUseCase;
import com.pas.cadastro.application.port.out.persistence.AeroportoPersistencePort;
import com.pas.cadastro.application.port.out.persistence.AeroviaPersistencePort;
import com.pas.cadastro.domain.model.Aeroporto;
import com.pas.cadastro.domain.model.Aerovia;
import com.pas.cadastro.domain.exception.DominioException;
import com.pas.cadastro.domain.exception.RecursoNaoEncontradoException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GerenciarAeroviaService implements GerenciarAeroviaUseCase {

    private final AeroviaPersistencePort aeroviaPort;
    private final AeroportoPersistencePort aeroportoPort;

    public GerenciarAeroviaService(AeroviaPersistencePort aeroviaPort,
                                   AeroportoPersistencePort aeroportoPort) {
        this.aeroviaPort = aeroviaPort;
        this.aeroportoPort = aeroportoPort;
    }

    @Override
    @Transactional
    public Aerovia cadastrar(String identificador, String origemCodigo, String destinoCodigo, double distanciaKm) {
        String idNormalizado = identificador.trim().toUpperCase();
        if (aeroviaPort.existePorIdentificador(idNormalizado)) {
            throw new DominioException("Aerovia ja existe e nao pode ser alterada ou substituida: " + idNormalizado);
        }
        Aeroporto origem = aeroportoPort.buscarPorCodigo(origemCodigo.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeroporto de origem nao encontrado: " + origemCodigo));
        Aeroporto destino = aeroportoPort.buscarPorCodigo(destinoCodigo.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeroporto de destino nao encontrado: " + destinoCodigo));

        Aerovia aerovia = new Aerovia(idNormalizado, origem, destino, distanciaKm);
        return aeroviaPort.salvar(aerovia);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Aerovia> listarTodas() {
        return aeroviaPort.listarTodas();
    }

    @Override
    @Transactional(readOnly = true)
    public Aerovia buscarPorIdentificador(String identificador) {
        return aeroviaPort.buscarPorIdentificador(identificador.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aerovia nao encontrada: " + identificador));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Aerovia> filtrar(String origem, String destino) {
        return aeroviaPort.listarTodas().stream()
                .filter(a -> origem == null ||
                        a.getOrigem().getCodigo().equalsIgnoreCase(origem.trim()))
                .filter(a -> destino == null ||
                        a.getDestino().getCodigo().equalsIgnoreCase(destino.trim()))
                .toList();
    }
}
