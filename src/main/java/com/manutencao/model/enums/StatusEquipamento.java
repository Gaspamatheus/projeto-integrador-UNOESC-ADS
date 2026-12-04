package com.manutencao.model.enums;

/**
 * Situacao de um equipamento agricola.
 * EM_MANUTENCAO e controlado pelo sistema: e definido ao abrir uma manutencao
 * e volta para ATIVO quando a ultima manutencao em aberto e concluida ou cancelada.
 */
public enum StatusEquipamento {
    ATIVO,
    EM_MANUTENCAO,
    INATIVO
}
