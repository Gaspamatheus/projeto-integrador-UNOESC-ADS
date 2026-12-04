package com.manutencao.exception;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Formato padrão do corpo de resposta quando ocorre um erro na API.
 *
 * @param timestamp momento em que o erro ocorreu
 * @param status    código HTTP (400, 404, 409...)
 * @param erro      descrição curta do status (ex.: "Not Found")
 * @param mensagem  mensagem legível explicando o problema
 * @param caminho   URI da requisição que falhou
 * @param campos    erros de validação por campo (vazio quando não se aplica)
 */
public record ErroResponse(
        LocalDateTime timestamp,
        int status,
        String erro,
        String mensagem,
        String caminho,
        List<CampoInvalido> campos) {

    /** Um campo do corpo da requisição que não passou na validação. */
    public record CampoInvalido(String campo, String mensagem) {
    }
}
