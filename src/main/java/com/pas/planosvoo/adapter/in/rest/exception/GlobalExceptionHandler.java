package com.pas.planosvoo.adapter.in.rest.exception;

import com.pas.planosvoo.domain.exception.DominioException;
import com.pas.planosvoo.domain.exception.RecursoNaoEncontradoException;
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
                        List.of("Um ou mais recursos (altitude de aerovia ou vaga de aeroporto) foram reservados simultaneamente ou ja existem.")));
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

    @ExceptionHandler(com.pas.planosvoo.domain.exception.AcessoNegadoException.class)
    public ResponseEntity<ErroApiResponse> handleAcessoNegado(
            com.pas.planosvoo.domain.exception.AcessoNegadoException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ErroApiResponse(
                        LocalDateTime.now(),
                        403,
                        "Acesso negado",
                        List.of(ex.getMessage())));
    }

    @ExceptionHandler(com.pas.planosvoo.application.exception.CadastroIndisponivelException.class)
    public ResponseEntity<ErroApiResponse> handleCadastroIndisponivel(
            com.pas.planosvoo.application.exception.CadastroIndisponivelException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ErroApiResponse(
                        LocalDateTime.now(),
                        503,
                        "Cadastro indisponivel",
                        List.of(ex.getMessage())));
    }
}
