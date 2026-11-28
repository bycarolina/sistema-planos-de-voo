package com.pas.planosvoo.application.port.in;

import com.pas.planosvoo.domain.entities.PlanoVoo;
import java.time.LocalDateTime;
import java.util.UUID;

public interface CriarPlanoVooUseCase {
    PlanoVoo executar(String pilotoId, String aeronavePrefixo,
                      String origemCodigo, String destinoCodigo,
                      LocalDateTime dataHoraPartida);

    PlanoVoo atualizarDadosBasicos(UUID planoId, String pilotoId, String aeronavePrefixo,
                                   String origemCodigo, String destinoCodigo,
                                   LocalDateTime dataHoraPartida);
}
