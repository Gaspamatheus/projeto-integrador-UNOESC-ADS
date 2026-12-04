package com.manutencao.frontend;

import io.swagger.v3.oas.annotations.Hidden;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Serve o app web (pasta app/, compilada em src/main/resources/static).
 *
 * <p>O app é uma SPA: quem troca de tela é o React Router, no navegador. Se o usuário recarregar
 * a página em /manutencoes/3, o servidor precisa devolver o index.html, e não um 404.
 * Estas rotas fazem isso para caminhos sem ponto (ou seja, que não são arquivos como .js ou .png)
 * e que não começam com api, v3 ou swagger-ui. Os endpoints da API têm caminhos fixos e por isso
 * sempre têm prioridade sobre estes padrões.</p>
 */
@Controller
@Hidden
public class FrontendController {

    private static final String PRIMEIRO_SEGMENTO = "{a:(?!api$|v3$|swagger-ui$)[^.]*}";

    @GetMapping({
            "/",
            "/" + PRIMEIRO_SEGMENTO,
            "/" + PRIMEIRO_SEGMENTO + "/{b:[^.]*}",
            "/" + PRIMEIRO_SEGMENTO + "/{b:[^.]*}/{c:[^.]*}"
    })
    public String app() {
        return "forward:/index.html";
    }
}
