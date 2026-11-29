package com.pas.planosvoo.application.exception;

public class CadastroIndisponivelException extends RuntimeException {

    public CadastroIndisponivelException(String mensagem) {
        super(mensagem);
    }

    public CadastroIndisponivelException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}