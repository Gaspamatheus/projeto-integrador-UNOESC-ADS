package com.manutencao.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Horas que um operador trabalhou com um equipamento em um dia. Alimenta o horímetro do equipamento. */
@Entity
@Table(name = "registro_horas_operacao")
public class RegistroHorasOperacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipamento_id", nullable = false)
    private EquipamentoAgricola equipamento;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "operador_id", nullable = false)
    private Operador operador;

    @Column(nullable = false)
    private LocalDate data;

    @Column(nullable = false, precision = 5, scale = 1)
    private BigDecimal horas;

    @Column(length = 255)
    private String observacao;

    /**
     * Identificador (UUID) gerado pelo app quando o lançamento é feito sem internet.
     * Se o app reenviar o mesmo lançamento ao sincronizar, a API reconhece o id e não duplica as horas.
     */
    @Column(name = "id_cliente", unique = true, length = 36)
    private String idCliente;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public EquipamentoAgricola getEquipamento() { return equipamento; }
    public void setEquipamento(EquipamentoAgricola equipamento) { this.equipamento = equipamento; }

    public Operador getOperador() { return operador; }
    public void setOperador(Operador operador) { this.operador = operador; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public BigDecimal getHoras() { return horas; }
    public void setHoras(BigDecimal horas) { this.horas = horas; }

    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }

    public String getIdCliente() { return idCliente; }
    public void setIdCliente(String idCliente) { this.idCliente = idCliente; }
}
