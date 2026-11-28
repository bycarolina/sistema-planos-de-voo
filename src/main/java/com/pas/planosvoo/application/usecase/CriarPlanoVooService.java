package com.pas.planosvoo.application.usecase;

import com.pas.planosvoo.application.port.in.CriarPlanoVooUseCase;
import com.pas.planosvoo.application.port.out.persistence.AeronavePersistencePort;
import com.pas.planosvoo.application.port.out.persistence.AeroportoPersistencePort;
import com.pas.planosvoo.application.port.out.persistence.PilotoPersistencePort;
import com.pas.planosvoo.application.port.out.persistence.PlanoVooPersistencePort;
import com.pas.planosvoo.domain.entities.Aeronave;
import com.pas.planosvoo.domain.entities.Aeroporto;
import com.pas.planosvoo.domain.entities.Piloto;
import com.pas.planosvoo.domain.entities.PlanoVoo;
import com.pas.planosvoo.domain.exception.RecursoNaoEncontradoException;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CriarPlanoVooService implements CriarPlanoVooUseCase {

    private final PlanoVooPersistencePort planoVooPort;
    private final PilotoPersistencePort pilotoPort;
    private final AeronavePersistencePort aeronavePort;
    private final AeroportoPersistencePort aeroportoPort;

    public CriarPlanoVooService(PlanoVooPersistencePort planoVooPort,
                                PilotoPersistencePort pilotoPort,
                                AeronavePersistencePort aeronavePort,
                                AeroportoPersistencePort aeroportoPort) {
        this.planoVooPort = planoVooPort;
        this.pilotoPort = pilotoPort;
        this.aeronavePort = aeronavePort;
        this.aeroportoPort = aeroportoPort;
    }

    @Override
    @Transactional
    public PlanoVoo executar(String pilotoId, String aeronavePrefixo,
                             String origemCodigo, String destinoCodigo,
                             LocalDateTime dataHoraPartida) {
        Piloto piloto = pilotoPort.buscarPorIdentificador(pilotoId.trim())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Piloto não encontrado: " + pilotoId));
        Aeronave aeronave = aeronavePort.buscarPorPrefixo(aeronavePrefixo.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeronave não encontrada: " + aeronavePrefixo));
        Aeroporto origem = aeroportoPort.buscarPorCodigo(origemCodigo.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeroporto de origem não encontrado: " + origemCodigo));
        Aeroporto destino = aeroportoPort.buscarPorCodigo(destinoCodigo.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeroporto de destino não encontrado: " + destinoCodigo));

        PlanoVoo plano = new PlanoVoo(null, piloto, aeronave, origem, destino, dataHoraPartida);
        return planoVooPort.salvar(plano);
    }

    @Override
    @Transactional
    public PlanoVoo atualizarDadosBasicos(UUID planoId, String pilotoId, String aeronavePrefixo,
                                          String origemCodigo, String destinoCodigo,
                                          LocalDateTime dataHoraPartida) {
        PlanoVoo plano = planoVooPort.buscarPorId(planoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Plano de voo não encontrado: " + planoId));
        plano.garantirEditavel();

        Piloto piloto = pilotoPort.buscarPorIdentificador(pilotoId.trim())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Piloto não encontrado: " + pilotoId));
        Aeronave aeronave = aeronavePort.buscarPorPrefixo(aeronavePrefixo.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeronave não encontrada: " + aeronavePrefixo));
        Aeroporto origem = aeroportoPort.buscarPorCodigo(origemCodigo.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeroporto de origem não encontrado: " + origemCodigo));
        Aeroporto destino = aeroportoPort.buscarPorCodigo(destinoCodigo.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeroporto de destino não encontrado: " + destinoCodigo));

        plano.atualizarDadosBasicos(piloto, aeronave, origem, destino, dataHoraPartida);
        return planoVooPort.salvar(plano);
    }
}
