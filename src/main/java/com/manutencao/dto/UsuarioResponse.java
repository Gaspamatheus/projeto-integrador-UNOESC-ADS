package com.manutencao.dto;

import com.manutencao.model.Mecanico;
import com.manutencao.model.Operador;
import com.manutencao.model.Usuario;
import com.manutencao.model.enums.Perfil;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.hibernate.Hibernate;

/**
 * Usuário devolvido pela API (de qualquer perfil). A senha nunca é exposta.
 * Campos específicos (matrícula, especialidade...) aparecem apenas no perfil correspondente.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record UsuarioResponse(
        Long id,
        String nome,
        String email,
        boolean ativo,
        Perfil perfil,
        String matricula,
        String especialidade,
        String registroProfissional) {

    public static UsuarioResponse from(Usuario usuario) {
        // unproxy: se o usuário veio de uma associação LAZY, obtém o objeto real para o instanceof funcionar
        Usuario u = (Usuario) Hibernate.unproxy(usuario);
        String matricula = null;
        String especialidade = null;
        String registro = null;
        if (u instanceof Operador operador) {
            matricula = operador.getMatricula();
        } else if (u instanceof Mecanico mecanico) {
            especialidade = mecanico.getEspecialidade();
            registro = mecanico.getRegistroProfissional();
        }
        return new UsuarioResponse(u.getId(), u.getNome(), u.getEmail(), u.isAtivo(), u.getPerfil(),
                matricula, especialidade, registro);
    }
}
