package com.manutencao.model.enums;

/**
 * Ciclo de vida de uma manutencao:
 * <pre>
 *   ABERTA -----> EM_ANDAMENTO -----> CONCLUIDA
 *     |                |
 *     +--> CANCELADA <-+
 * </pre>
 */
public enum StatusManutencao {
    ABERTA,
    EM_ANDAMENTO,
    CONCLUIDA,
    CANCELADA;

    /** Concluida ou cancelada: a manutencao nao pode mais ser alterada. */
    public boolean isFinalizado() {
        return this == CONCLUIDA || this == CANCELADA;
    }

    /** Indica se a transicao do status atual para {@code novo} e permitida. */
    public boolean podeMudarPara(StatusManutencao novo) {
        return switch (this) {
            case ABERTA -> novo == EM_ANDAMENTO || novo == CANCELADA;
            case EM_ANDAMENTO -> novo == CONCLUIDA || novo == CANCELADA;
            case CONCLUIDA, CANCELADA -> false;
        };
    }
}
