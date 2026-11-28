package com.pas.planosvoo.application.usecase;

import com.pas.planosvoo.application.dto.TrechoInput;
import com.pas.planosvoo.application.port.in.DefinirPercursoUseCase;
import com.pas.planosvoo.application.port.out.cadastro.ConsultaAeroviaPort;
import com.pas.planosvoo.application.port.out.persistence.PlanoVooPersistencePort;
import com.pas.planosvoo.domain.model.Aerovia;
import com.pas.planosvoo.domain.model.PlanoVoo;
import com.pas.planosvoo.domain.exception.RecursoNaoEncontradoException;
import com.pas.planosvoo.domain.vo.Trecho;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DefinirPercursoService implements DefinirPercursoUseCase {

    private final PlanoVooPersistencePort planoVooPort;
    private final ConsultaAeroviaPort aeroviaPort;

    public DefinirPercursoService(PlanoVooPersistencePort planoVooPort,
                                  ConsultaAeroviaPort aeroviaPort) {
        this.planoVooPort = planoVooPort;
        this.aeroviaPort = aeroviaPort;
    }

    @Override
    @Transactional
    public PlanoVoo executar(String username, UUID planoId, List<TrechoInput> trechosInput) {
        PlanoVoo plano = planoVooPort.buscarPorId(planoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Plano de voo não encontrado: " + planoId));
        plano.garantirProprietario(username);
        plano.garantirEditavel();

        double velocidadeCruzeiro = plano.getAeronave().getVelocidadeCruzeiroKmh();
        List<Trecho> trechos = new ArrayList<>();

        for (int i = 0; i < trechosInput.size(); i++) {
            TrechoInput input = trechosInput.get(i);
            Aerovia aerovia = aeroviaPort.buscarPorIdentificador(input.aeroviaId().trim().toUpperCase())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Aerovia não encontrada: " + input.aeroviaId()));

            LocalDateTime chegadaCalculada = aerovia.calcularHorarioChegada(input.horarioEntrada(), velocidadeCruzeiro);

            Trecho trecho = new Trecho(
                    i + 1,
                    aerovia,
                    input.altitudePes(),
                    input.horarioEntrada(),
                    chegadaCalculada,
                    input.tipoPassagem(),
                    input.vagaPretendida(),
                    input.tempoPermanenciaMinutos()
            );
            trechos.add(trecho);
        }

        plano.definirPercurso(trechos);
        return planoVooPort.salvar(plano);
    }
}
