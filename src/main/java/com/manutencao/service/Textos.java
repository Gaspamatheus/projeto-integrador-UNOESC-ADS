package com.manutencao.service;

/** Utilitários de texto usados pelos services. */
final class Textos {

    private Textos() {
    }

    /** Remove espaços das pontas; texto nulo ou só com espaços vira {@code null}. */
    static String limparOuNulo(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        return texto.trim();
    }

    static boolean vazio(String texto) {
        return texto == null || texto.isBlank();
    }
}
