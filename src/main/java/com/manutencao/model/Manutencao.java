package com.manutencao.model;

import com.manutencao.model.enums.Prioridade;
import com.manutencao.model.enums.StatusManutencao;
import com.manutencao.model.enums.TipoManutencao;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Ordem de manutenção de um equipamento: quem pediu, quem executa, situação e itens usados. */
@Entity
@Table(name = "manutencao")
public class Manutencao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipamento_id", nullable = false)
    private EquipamentoAgricola equipamento;

    /** Quem abriu a manutenção: qualquer usuário (gestor, operador ou mecânico). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "solicitante_id", nullable = false)
    private Usuario solicitante;

    /** Mecânico responsável. Opcional na abertura, obrigatório para iniciar a manutenção. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mecanico_id")
    private Mecanico mecanico;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoManutencao tipo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "data_abertura", nullable = false)
    private LocalDateTime dataAbertura;

    @Column(name = "data_prevista")
    private LocalDate dataPrevista;

    @Column(name = "data_conclusao")
    private LocalDateTime dataConclusao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusManutencao status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Prioridade prioridade;

    /** Soma dos itens (quantidade x valor unitário). Calculado pelo sistema, nunca informado pelo usuário. */
    @Column(name = "custo_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal custoTotal = BigDecimal.ZERO;

    /**
     * Identificador (UUID) gerado pelo app quando a solicitação é feita sem internet.
     * Se o app reenviar a mesma solicitação ao sincronizar, a API reconhece o id e não abre outra manutenção.
     */
    @Column(name = "id_cliente", unique = true, length = 36)
    private String idCliente;

    @OneToMany(mappedBy = "manutencao", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<ItemManutencao> itens = new ArrayList<>();

    /** Vincula o item a esta manutenção e atualiza o custo total. */
    public void adicionarItem(ItemManutencao item) {
        item.setManutencao(this);
        itens.add(item);
        recalcularCustoTotal();
    }

    /** Remove o item (apagado do banco por orphanRemoval) e atualiza o custo total. */
    public void removerItem(ItemManutencao item) {
        itens.remove(item);
        item.setManutencao(null);
        recalcularCustoTotal();
    }

    public void recalcularCustoTotal() {
        custoTotal = itens.stream()
                .map(ItemManutencao::getValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    public boolean isFinalizada() {
        return status.isFinalizado();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public EquipamentoAgricola getEquipamento() { return equipamento; }
    public void setEquipamento(EquipamentoAgricola equipamento) { this.equipamento = equipamento; }

    public Usuario getSolicitante() { return solicitante; }
    public void setSolicitante(Usuario solicitante) { this.solicitante = solicitante; }

    public Mecanico getMecanico() { return mecanico; }
    public void setMecanico(Mecanico mecanico) { this.mecanico = mecanico; }

    public TipoManutencao getTipo() { return tipo; }
    public void setTipo(TipoManutencao tipo) { this.tipo = tipo; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public LocalDateTime getDataAbertura() { return dataAbertura; }
    public void setDataAbertura(LocalDateTime dataAbertura) { this.dataAbertura = dataAbertura; }

    public LocalDate getDataPrevista() { return dataPrevista; }
    public void setDataPrevista(LocalDate dataPrevista) { this.dataPrevista = dataPrevista; }

    public LocalDateTime getDataConclusao() { return dataConclusao; }
    public void setDataConclusao(LocalDateTime dataConclusao) { this.dataConclusao = dataConclusao; }

    public StatusManutencao getStatus() { return status; }
    public void setStatus(StatusManutencao status) { this.status = status; }

    public Prioridade getPrioridade() { return prioridade; }
    public void setPrioridade(Prioridade prioridade) { this.prioridade = prioridade; }

    public BigDecimal getCustoTotal() { return custoTotal; }
    public void setCustoTotal(BigDecimal custoTotal) { this.custoTotal = custoTotal; }

    public String getIdCliente() { return idCliente; }
    public void setIdCliente(String idCliente) { this.idCliente = idCliente; }

    public List<ItemManutencao> getItens() { return itens; }
}
