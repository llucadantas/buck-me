package com.buckme.common.exception;

/**
 * Exceção lançada quando um recurso solicitado não é encontrado na base de dados.
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
