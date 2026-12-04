package com.manutencao.model;

import com.manutencao.model.enums.StatusEquipamento;
import jakarta.persistence.*;

import java.math.BigDecimal;

/** Maquinário agrícola (trator, colheitadeira, pulverizador...) que recebe manutenções. */
@Entity
@Table(name = "equipamento_agricola")
public class EquipamentoAgricola {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Número de patrimônio da fazenda: identifica a máquina de forma única. */
    @Column(nullable = false, unique = true, length = 30)
    private String patrimonio;

    @Column(nullable = false, length = 50)
    private String tipo;

    @Column(nullable = false, length = 50)
    private String marca;

    @Column(nullable = false, length = 80)
    private String modelo;

    @Column(nullable = false)
    private Integer ano;

    /** Total de horas trabalhadas. Atualizado automaticamente pelos registros de horas de operação. */
    @Column(nullable = false, precision = 10, scale = 1)
    private BigDecimal horimetro = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusEquipamento status = StatusEquipamento.ATIVO;

    /** Soma horas trabalhadas ao horímetro. */
    public void adicionarHoras(BigDecimal horas) {
        horimetro = horimetro.add(horas);
    }

    /** Desconta horas do horímetro (ao corrigir ou excluir um registro de horas), sem deixá-lo negativo. */
    public void removerHoras(BigDecimal horas) {
        horimetro = horimetro.subtract(horas).max(BigDecimal.ZERO);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPatrimonio() { return patrimonio; }
    public void setPatrimonio(String patrimonio) { this.patrimonio = patrimonio; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public Integer getAno() { return ano; }
    public void setAno(Integer ano) { this.ano = ano; }

    public BigDecimal getHorimetro() { return horimetro; }
    public void setHorimetro(BigDecimal horimetro) { this.horimetro = horimetro; }

    public StatusEquipamento getStatus() { return status; }
    public void setStatus(StatusEquipamento status) { this.status = status; }
}
