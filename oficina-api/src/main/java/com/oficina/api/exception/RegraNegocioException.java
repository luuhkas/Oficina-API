package com.oficina.api.exception;

/**
 * Lancada quando uma regra de negocio e violada.
 * Mapeada para HTTP 400 pelo GlobalExceptionHandler.
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
