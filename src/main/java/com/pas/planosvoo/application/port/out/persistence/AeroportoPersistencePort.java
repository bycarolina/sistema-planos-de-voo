package com.pas.planosvoo.application.port.out.persistence;

import com.pas.planosvoo.application.port.out.cadastro.ConsultaAeroportoPort;
import com.pas.planosvoo.domain.model.Aeroporto;

public interface AeroportoPersistencePort extends ConsultaAeroportoPort {
    Aeroporto salvar(Aeroporto aeroporto);
}
