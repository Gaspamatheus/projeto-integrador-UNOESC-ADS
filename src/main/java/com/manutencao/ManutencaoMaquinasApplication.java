package com.manutencao;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada da API de registro de manutencao de maquinarios agricolas.
 *
 * <p>Ao iniciar, o Spring Boot sobe o servidor web na porta 8080, conecta no MySQL
 * e publica a documentacao Swagger em {@code /swagger-ui.html}.</p>
 */
@SpringBootApplication
public class ManutencaoMaquinasApplication {

    public static void main(String[] args) {
        SpringApplication.run(ManutencaoMaquinasApplication.class, args);
    }
}
