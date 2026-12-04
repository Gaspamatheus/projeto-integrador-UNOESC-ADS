package com.manutencao.exception;

/**
 * Lançada quando um registro buscado pelo id não existe no banco.
 * O {@link GlobalExceptionHandler} converte esta exceção em resposta HTTP 404.
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String recurso, Long id) {
        super(recurso + " com id " + id + " não encontrado(a)");
    }
}
