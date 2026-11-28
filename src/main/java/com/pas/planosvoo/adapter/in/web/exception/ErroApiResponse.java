package com.pas.planosvoo.adapter.in.web.exception;

import java.time.LocalDateTime;
import java.util.List;

public record ErroApiResponse(
        LocalDateTime timestamp,
        int status,
        String erro,
        List<String> detalhes
) {}
