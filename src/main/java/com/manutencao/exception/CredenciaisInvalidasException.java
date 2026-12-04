package com.manutencao.exception;

/**
 * Lançada quando o login falha (e-mail ou senha errados, ou usuário desativado).
 * O {@link GlobalExceptionHandler} converte esta exceção em resposta HTTP 401.
 */
public class CredenciaisInvalidasException extends RuntimeException {

    public CredenciaisInvalidasException(String mensagem) {
        super(mensagem);
    }
}
