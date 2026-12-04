package com.manutencao.model;

import com.manutencao.model.enums.Perfil;
import jakarta.persistence.*;

/** Mecânico: responsável por executar as manutenções. */
@Entity
@Table(name = "mecanico")
@PrimaryKeyJoinColumn(name = "usuario_id")
@DiscriminatorValue("MECANICO")
public class Mecanico extends Usuario {

    @Column(length = 100)
    private String especialidade;

    @Column(name = "registro_profissional", nullable = false, unique = true, length = 30)
    private String registroProfissional;

    @Override
    public Perfil getPerfil() {
        return Perfil.MECANICO;
    }

    public String getEspecialidade() { return especialidade; }
    public void setEspecialidade(String especialidade) { this.especialidade = especialidade; }

    public String getRegistroProfissional() { return registroProfissional; }
    public void setRegistroProfissional(String registroProfissional) { this.registroProfissional = registroProfissional; }
}
