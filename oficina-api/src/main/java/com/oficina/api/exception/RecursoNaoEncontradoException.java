package com.oficina.api.exception;

/**
 * Lancada quando o recurso solicitado nao existe no banco.
 * Mapeada para HTTP 404 pelo GlobalExceptionHandler.
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }

    public RecursoNaoEncontradoException(String entidade, Long id) {
        super(entidade + " com id " + id + " nao encontrado(a)");
    }
}
