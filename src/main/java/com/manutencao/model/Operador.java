package com.manutencao.model;

import com.manutencao.model.enums.Perfil;
import jakarta.persistence.*;

/** Operador de máquinas: informa as horas trabalhadas e pode solicitar manutenções. */
@Entity
@Table(name = "operador")
@PrimaryKeyJoinColumn(name = "usuario_id")
@DiscriminatorValue("OPERADOR")
public class Operador extends Usuario {

    @Column(nullable = false, unique = true, length = 30)
    private String matricula;

    @Override
    public Perfil getPerfil() {
        return Perfil.OPERADOR;
    }

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }
}
