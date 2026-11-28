package com.pas.planosvoo.application.usecase;

import com.pas.planosvoo.application.dto.DisponibilidadeAeroportoOutput;
import com.pas.planosvoo.application.dto.DisponibilidadeAeroviaOutput;
import com.pas.planosvoo.application.port.in.ConsultarDisponibilidadeUseCase;
import com.pas.planosvoo.application.port.out.persistence.AeroportoPersistencePort;
import com.pas.planosvoo.application.port.out.persistence.AeroviaPersistencePort;
import com.pas.planosvoo.application.port.out.persistence.ReservaAeroviaPersistencePort;
import com.pas.planosvoo.application.port.out.persistence.ReservaVagaPersistencePort;
import com.pas.planosvoo.domain.entities.Aeroporto;
import com.pas.planosvoo.domain.entities.Aerovia;
import com.pas.planosvoo.domain.exception.RecursoNaoEncontradoException;
import com.pas.planosvoo.domain.policy.RegraOperacaoAeronave;
import com.pas.planosvoo.domain.service.CalculadorSlotsService;
import com.pas.planosvoo.domain.vo.SlotHorario;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConsultarDisponibilidadeService implements ConsultarDisponibilidadeUseCase {

    private final AeroviaPersistencePort aeroviaPort;
    private final AeroportoPersistencePort aeroportoPort;
    private final ReservaAeroviaPersistencePort reservaAeroviaPort;
    private final ReservaVagaPersistencePort reservaVagaPort;
    private final CalculadorSlotsService calculadorSlots;

    public ConsultarDisponibilidadeService(AeroviaPersistencePort aeroviaPort,
                                           AeroportoPersistencePort aeroportoPort,
                                           ReservaAeroviaPersistencePort reservaAeroviaPort,
                                           ReservaVagaPersistencePort reservaVagaPort,
                                           CalculadorSlotsService calculadorSlots) {
        this.aeroviaPort = aeroviaPort;
        this.aeroportoPort = aeroportoPort;
        this.reservaAeroviaPort = reservaAeroviaPort;
        this.reservaVagaPort = reservaVagaPort;
        this.calculadorSlots = calculadorSlots;
    }

    @Override
    @Transactional(readOnly = true)
    public DisponibilidadeAeroviaOutput consultarAerovia(String aeroviaId, LocalDateTime inicio, LocalDateTime fim) {
        Aerovia aerovia = aeroviaPort.buscarPorIdentificador(aeroviaId.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aerovia não encontrada: " + aeroviaId));

        List<SlotHorario> slots = calculadorSlots.calcularSlots(inicio, fim);
        Set<Integer> ocupadasSet = reservaAeroviaPort.buscarAltitudesOcupadas(aerovia.getIdentificador(), slots);

        List<Integer> todasAltitudes = RegraOperacaoAeronave.listarTodasAltitudesValidas();
        List<Integer> disponiveis = todasAltitudes.stream()
                .filter(alt -> !ocupadasSet.contains(alt))
                .toList();
        List<Integer> ocupadas = todasAltitudes.stream()
                .filter(ocupadasSet::contains)
                .toList();

        return new DisponibilidadeAeroviaOutput(
                aerovia.getIdentificador(),
                aerovia.getOrigem().getCodigo(),
                aerovia.getDestino().getCodigo(),
                inicio,
                fim,
                slots.stream().map(SlotHorario::toString).toList(),
                disponiveis,
                ocupadas
        );
    }

    @Override
    @Transactional(readOnly = true)
    public DisponibilidadeAeroportoOutput consultarAeroporto(String aeroportoCodigo, LocalDateTime inicio, LocalDateTime fim) {
        Aeroporto aeroporto = aeroportoPort.buscarPorCodigo(aeroportoCodigo.trim().toUpperCase())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeroporto não encontrado: " + aeroportoCodigo));

        List<SlotHorario> slots = calculadorSlots.calcularSlots(inicio, fim);
        Set<Integer> ocupadasSet = reservaVagaPort.buscarVagasOcupadas(aeroporto.getCodigo(), slots);

        List<Integer> disponiveis = new ArrayList<>();
        List<Integer> ocupadas = new ArrayList<>();
        for (int vaga = 1; vaga <= aeroporto.getTotalVagas(); vaga++) {
            if (ocupadasSet.contains(vaga)) {
                ocupadas.add(vaga);
            } else {
                disponiveis.add(vaga);
            }
        }

        return new DisponibilidadeAeroportoOutput(
                aeroporto.getCodigo(),
                aeroporto.getNome(),
                aeroporto.getTotalVagas(),
                inicio,
                fim,
                slots.stream().map(SlotHorario::toString).toList(),
                disponiveis,
                ocupadas
        );
    }
}
