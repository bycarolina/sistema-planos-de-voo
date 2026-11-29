package com.pas.cadastro.adapter.in.rest.exception;

import com.pas.cadastro.domain.exception.DominioException;
import com.pas.cadastro.domain.exception.RecursoNaoEncontradoException;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<ErroApiResponse> handleNotFound(RecursoNaoEncontradoException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErroApiResponse(LocalDateTime.now(), 404, "Recurso nao encontrado", List.of(ex.getMessage())));
    }

    @ExceptionHandler(DominioException.class)
    public ResponseEntity<ErroApiResponse> handleDominio(DominioException ex) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ErroApiResponse(LocalDateTime.now(), 422, "Violacao de regra de negocio", List.of(ex.getMessage())));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErroApiResponse> handleConflitoIntegridade(DataIntegrityViolationException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErroApiResponse(LocalDateTime.now(), 409, "Conflito de concorrencia ou integridade de recurso",
                        List.of("O recurso informado ja existe ou viola uma restricao de integridade.")));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErroApiResponse> handleValidation(MethodArgumentNotValidException ex) {
        List<String> erros = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .toList();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErroApiResponse(LocalDateTime.now(), 400, "Dados de requisicao invalidos", erros));
    }

    @ExceptionHandler({IllegalArgumentException.class, HttpMessageNotReadableException.class})
    public ResponseEntity<ErroApiResponse> handleBadRequest(Exception ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErroApiResponse(LocalDateTime.now(), 400, "Requisicao ou parametro invalido", List.of(ex.getMessage())));
    }
}
