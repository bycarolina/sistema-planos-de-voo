package com.pas.cadastro.application.port.out.persistence;

import com.pas.cadastro.application.port.out.cadastro.ConsultaAeroportoPort;
import com.pas.cadastro.domain.model.Aeroporto;

public interface AeroportoPersistencePort extends ConsultaAeroportoPort {
    Aeroporto salvar(Aeroporto aeroporto);
}
