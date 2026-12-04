package com.manutencao.repository;

import com.manutencao.model.Mecanico;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MecanicoRepository extends JpaRepository<Mecanico, Long> {

    boolean existsByRegistroProfissionalIgnoreCase(String registroProfissional);

    boolean existsByRegistroProfissionalIgnoreCaseAndIdNot(String registroProfissional, Long id);
}
