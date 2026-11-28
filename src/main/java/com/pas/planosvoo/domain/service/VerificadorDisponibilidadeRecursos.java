package com.pas.planosvoo.domain.service;

import com.pas.planosvoo.domain.vo.SlotHorario;

public interface VerificadorDisponibilidadeRecursos {
    boolean aeroviaOcupada(String aeroviaId, int altitudePes, SlotHorario slot);
    boolean vagaOcupada(String aeroportoCodigo, int numeroVaga, SlotHorario slot);
}
