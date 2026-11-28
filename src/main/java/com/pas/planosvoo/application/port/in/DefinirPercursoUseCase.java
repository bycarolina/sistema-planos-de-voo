package com.pas.planosvoo.application.port.in;

import com.pas.planosvoo.application.dto.TrechoInput;
import com.pas.planosvoo.domain.model.PlanoVoo;
import java.util.List;
import java.util.UUID;

public interface DefinirPercursoUseCase {
    PlanoVoo executar(String username, UUID planoId, List<TrechoInput> trechosInput);
}
