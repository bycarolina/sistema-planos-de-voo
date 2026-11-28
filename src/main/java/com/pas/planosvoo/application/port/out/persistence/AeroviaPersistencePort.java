package com.pas.planosvoo.application.port.out.persistence;

import com.pas.planosvoo.application.port.out.cadastro.ConsultaAeroviaPort;
import com.pas.planosvoo.domain.model.Aerovia;

public interface AeroviaPersistencePort extends ConsultaAeroviaPort {
    Aerovia salvar(Aerovia aerovia);
}
