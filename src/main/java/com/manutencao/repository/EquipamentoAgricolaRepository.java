package com.manutencao.repository;

import com.manutencao.model.EquipamentoAgricola;
import com.manutencao.model.enums.StatusEquipamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EquipamentoAgricolaRepository extends JpaRepository<EquipamentoAgricola, Long> {

    boolean existsByPatrimonioIgnoreCase(String patrimonio);

    boolean existsByPatrimonioIgnoreCaseAndIdNot(String patrimonio, Long id);

    List<EquipamentoAgricola> findByStatusOrderByPatrimonio(StatusEquipamento status);
}
