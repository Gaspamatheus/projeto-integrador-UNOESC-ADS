package com.manutencao.repository;

import com.manutencao.model.Peca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PecaRepository extends JpaRepository<Peca, Long> {

    boolean existsByCodigoIgnoreCase(String codigo);

    boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);

    /** Peças com saldo igual ou abaixo do estoque mínimo (precisam de reposição). */
    @Query("select p from Peca p where p.quantidadeEstoque <= p.estoqueMinimo order by p.nome")
    List<Peca> findComEstoqueBaixo();
}
