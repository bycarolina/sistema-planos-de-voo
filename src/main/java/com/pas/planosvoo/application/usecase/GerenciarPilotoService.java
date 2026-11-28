package com.pas.planosvoo.application.usecase;

import com.pas.planosvoo.application.port.in.GerenciarPilotoUseCase;
import com.pas.planosvoo.application.port.out.persistence.PilotoPersistencePort;
import com.pas.planosvoo.domain.entities.Piloto;
import com.pas.planosvoo.domain.exception.DominioException;
import com.pas.planosvoo.domain.exception.RecursoNaoEncontradoException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GerenciarPilotoService implements GerenciarPilotoUseCase {

    private final PilotoPersistencePort pilotoPort;

    public GerenciarPilotoService(PilotoPersistencePort pilotoPort) {
        this.pilotoPort = pilotoPort;
    }

    @Override
    @Transactional
    public Piloto cadastrar(String identificador, String nome) {
        String idNormalizado = identificador.trim();
        if (pilotoPort.existePorIdentificador(idNormalizado)) {
            throw new DominioException("Já existe um piloto cadastrado com o identificador: " + idNormalizado);
        }
        return pilotoPort.salvar(new Piloto(idNormalizado, nome));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Piloto> listarTodos() {
        return pilotoPort.listarTodos();
    }

    @Override
    @Transactional(readOnly = true)
    public Piloto buscarPorIdentificador(String identificador) {
        return pilotoPort.buscarPorIdentificador(identificador.trim())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Piloto não encontrado: " + identificador));
    }
}
