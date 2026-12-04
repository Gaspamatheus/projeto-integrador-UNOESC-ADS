package com.manutencao.exception;

/**
 * Lançada quando uma operação conflita com o estado atual dos dados ou com uma regra de negócio
 * (ex.: cadastro duplicado, estoque insuficiente, exclusão de registro com vínculos,
 * transição de status inválida).
 * O {@link GlobalExceptionHandler} converte esta exceção em resposta HTTP 409.
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
