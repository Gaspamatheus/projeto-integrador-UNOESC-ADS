package com.manutencao.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração da documentação OpenAPI/Swagger.
 * Os endpoints são descobertos automaticamente pelo springdoc a partir dos controllers;
 * aqui ficam os metadados do topo da página e o padrão de nomes das operações.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI manutencaoOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Manutenção de Maquinários Agrícolas")
                        .version("1.0.0")
                        .description("""
                                CRUD para registro e acompanhamento das manutenções de máquinas agrícolas \
                                (Projeto Integrador - Unoesc).

                                **Fluxo principal:** cadastre equipamentos, peças e usuários → abra uma manutenção \
                                → adicione peças e serviços (o estoque e o custo total são atualizados) → \
                                mude o status para EM_ANDAMENTO e depois CONCLUIDA.

                                Erros seguem sempre o mesmo formato JSON: 400 (dados inválidos), \
                                404 (registro não encontrado) e 409 (regra de negócio)."""));
    }

    /**
     * Gera operationIds únicos e legíveis no formato método + recurso
     * (ex.: listarEquipamento, criarManutencao). Sem isso o springdoc numera os métodos
     * repetidos entre controllers (buscar_1, buscar_2...), o que atrapalha geradores de cliente do front-end.
     */
    @Bean
    public OperationCustomizer operationIdComRecurso() {
        return (operation, handlerMethod) -> {
            String recurso = handlerMethod.getBeanType().getSimpleName().replace("Controller", "");
            operation.setOperationId(handlerMethod.getMethod().getName() + recurso);
            return operation;
        };
    }
}
