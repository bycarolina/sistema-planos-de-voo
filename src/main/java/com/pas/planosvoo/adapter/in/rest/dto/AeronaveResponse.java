package com.pas.planosvoo.adapter.in.rest.dto;

import com.pas.planosvoo.domain.model.Aeronave;
import com.pas.planosvoo.domain.model.AeronaveComercialCarga;
import com.pas.planosvoo.domain.model.AeronaveComercialPassageiros;
import com.pas.planosvoo.domain.model.AeronaveParticular;

public record AeronaveResponse(
        String prefixo,
        String categoria,
        double velocidadeCruzeiroKmh,
        double autonomiaNominalKm,
        double autonomiaSeguraKm,
        String empresaManutencao,
        String companhiaAerea,
        Integer capacidadePassageiros,
        Double capacidadeCargaToneladas
) {
    public static AeronaveResponse from(Aeronave a) {
        String emp = a instanceof AeronaveParticular p ? p.getEmpresaManutencao() : null;
        String cia = a instanceof AeronaveComercialPassageiros pax ? pax.getCompanhiaAerea()
                : (a instanceof AeronaveComercialCarga cargo ? cargo.getCompanhiaAerea() : null);
        Integer capPax = a instanceof AeronaveComercialPassageiros pax ? pax.getCapacidadePassageiros() : null;
        Double capCarga = a instanceof AeronaveComercialCarga cargo ? cargo.getCapacidadeCargaToneladas() : null;

        return new AeronaveResponse(
                a.getPrefixo(),
                a.getTipoCategoria(),
                a.getVelocidadeCruzeiroKmh(),
                a.getAutonomiaNominalKm(),
                a.autonomiaSeguraKm(),
                emp,
                cia,
                capPax,
                capCarga
        );
    }
}
