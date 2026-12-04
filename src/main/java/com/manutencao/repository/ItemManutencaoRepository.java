package com.manutencao.repository;

import com.manutencao.model.ItemManutencao;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemManutencaoRepository extends JpaRepository<ItemManutencao, Long> {

    boolean existsByPecaId(Long pecaId);
}
