package com.manutencao.exception;

/**
 * Lançada quando os dados enviados são inválidos de um jeito que as anotações de validação
 * não conseguem expressar (ex.: campo obrigatório só para um tipo de item, período invertido).
 * O {@link GlobalExceptionHandler} converte esta exceção em resposta HTTP 400.
 */
public class DadosInvalidosException extends RuntimeException {

    public DadosInvalidosException(String mensagem) {
        super(mensagem);
    }
}
