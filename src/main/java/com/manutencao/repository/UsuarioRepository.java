package com.manutencao.repository;

import com.manutencao.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/** Acesso à tabela usuario (todos os perfis). */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    /** Gestores são os usuários "puros", sem subclasse (TYPE(u) = Usuario). */
    @Query("select u from Usuario u where type(u) = Usuario order by u.nome")
    List<Usuario> findGestores();

    @Query("select u from Usuario u where u.id = :id and type(u) = Usuario")
    Optional<Usuario> findGestorById(@Param("id") Long id);
}
