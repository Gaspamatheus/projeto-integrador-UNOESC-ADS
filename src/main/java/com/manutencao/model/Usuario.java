package com.manutencao.model;

import com.manutencao.model.enums.Perfil;
import jakarta.persistence.*;

/**
 * Usuário do sistema.
 *
 * <p>Mapeado com herança JOINED: os dados comuns ficam na tabela {@code usuario} e os
 * específicos nas tabelas {@code operador} e {@code mecanico}, que compartilham a mesma chave.
 * A coluna {@code perfil} identifica o tipo de cada registro.</p>
 *
 * <p>Um usuário sem tabela de especialização é um <b>GESTOR</b>: por isso esta classe é concreta
 * e usa o valor discriminador "GESTOR".</p>
 */
@Entity
@Table(name = "usuario")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "perfil", discriminatorType = DiscriminatorType.STRING, length = 20)
@DiscriminatorValue("GESTOR")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    /** Hash BCrypt da senha (nunca a senha em texto puro). */
    @Column(nullable = false, length = 100)
    private String senha;

    @Column(nullable = false)
    private boolean ativo = true;

    /** Perfil do usuário. Sobrescrito nas subclasses {@link Operador} e {@link Mecanico}. */
    public Perfil getPerfil() {
        return Perfil.GESTOR;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
}
