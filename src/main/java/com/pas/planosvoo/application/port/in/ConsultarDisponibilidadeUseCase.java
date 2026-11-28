package com.pas.planosvoo.application.port.in;

import com.pas.planosvoo.application.dto.DisponibilidadeAeroportoOutput;
import com.pas.planosvoo.application.dto.DisponibilidadeAeroviaOutput;
import java.time.LocalDateTime;

public interface ConsultarDisponibilidadeUseCase {
    DisponibilidadeAeroviaOutput consultarAerovia(String aeroviaId, LocalDateTime inicio, LocalDateTime fim);
    DisponibilidadeAeroportoOutput consultarAeroporto(String aeroportoCodigo, LocalDateTime inicio, LocalDateTime fim);
}
