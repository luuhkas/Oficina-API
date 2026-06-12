package com.oficina.api.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Captura excecoes lancadas por qualquer controller e devolve respostas
 * estruturadas no formato ProblemDetail (RFC 7807).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ProblemDetail handleNaoEncontrado(RecursoNaoEncontradoException ex) {
        return montar(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(RegraNegocioException.class)
    public ProblemDetail handleRegraNegocio(RegraNegocioException ex) {
        return montar(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidacao(MethodArgumentNotValidException ex) {
        Map<String, String> erros = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(
                f -> erros.put(f.getField(), f.getDefaultMessage())
        );
        ProblemDetail pd = montar(HttpStatus.BAD_REQUEST, "Dados invalidos");
        pd.setProperty("erros", erros);
        return pd;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTipoErrado(MethodArgumentTypeMismatchException ex) {
        return montar(HttpStatus.BAD_REQUEST,
                "Parametro '" + ex.getName() + "' tem tipo invalido. Esperado: " +
                        (ex.getRequiredType() != null ? ex.getRequiredType().getSimpleName() : "?"));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleIntegridade(DataIntegrityViolationException ex) {
        String mensagem = "Violacao de integridade no banco";
        if (ex.getMostSpecificCause() != null) {
            mensagem += ": " + ex.getMostSpecificCause().getMessage();
        }
        return montar(HttpStatus.CONFLICT, mensagem);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleCredenciais(BadCredentialsException ex) {
        return montar(HttpStatus.UNAUTHORIZED, "Email ou senha invalidos");
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAutenticacao(AuthenticationException ex) {
        return montar(HttpStatus.UNAUTHORIZED, "Falha de autenticacao");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAcessoNegado(AccessDeniedException ex) {
        return montar(HttpStatus.FORBIDDEN, "Acesso negado: perfil insuficiente para este recurso");
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGenerico(Exception ex) {
        return montar(HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno: " + ex.getMessage());
    }

    private ProblemDetail montar(HttpStatus status, String detalhe) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detalhe);
        pd.setProperty("timestamp", LocalDateTime.now());
        return pd;
    }
}
