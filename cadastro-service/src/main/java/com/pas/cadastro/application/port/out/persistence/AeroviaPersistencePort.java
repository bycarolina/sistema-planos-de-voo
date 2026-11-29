package com.pas.cadastro.application.port.out.persistence;

import com.pas.cadastro.application.port.out.cadastro.ConsultaAeroviaPort;
import com.pas.cadastro.domain.model.Aerovia;

public interface AeroviaPersistencePort extends ConsultaAeroviaPort {
    Aerovia salvar(Aerovia aerovia);
}
