package com.manutencao.model;

import com.manutencao.exception.RegraNegocioException;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Peça ou insumo usado nas manutenções (filtro, óleo, correia...).
 * O controle de estoque (antiga tabela ESTOQUE) fica na própria peça.
 */
@Entity
@Table(name = "peca")
public class Peca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(length = 80)
    private String fabricante;

    /** Unidade de medida: UN, L, KG, M... */
    @Column(nullable = false, length = 10)
    private String unidade;

    /** Abaixo (ou igual) a esta quantidade a peça aparece na lista de estoque baixo. */
    @Column(name = "estoque_minimo", nullable = false, precision = 10, scale = 2)
    private BigDecimal estoqueMinimo = BigDecimal.ZERO;

    @Column(name = "quantidade_estoque", nullable = false, precision = 10, scale = 2)
    private BigDecimal quantidadeEstoque = BigDecimal.ZERO;

    @Column(length = 80)
    private String localizacao;

    @Column(name = "ultima_atualizacao_estoque")
    private LocalDateTime ultimaAtualizacaoEstoque;

    /** Retira a quantidade do estoque. Falha se não houver saldo suficiente. */
    public void baixarEstoque(BigDecimal quantidade) {
        if (quantidadeEstoque.compareTo(quantidade) < 0) {
            throw new RegraNegocioException("Estoque insuficiente da peça " + codigo + ": disponível "
                    + quantidadeEstoque.stripTrailingZeros().toPlainString() + " " + unidade
                    + ", solicitado " + quantidade.stripTrailingZeros().toPlainString() + " " + unidade);
        }
        quantidadeEstoque = quantidadeEstoque.subtract(quantidade);
        ultimaAtualizacaoEstoque = LocalDateTime.now();
    }

    /** Devolve a quantidade ao estoque (item removido ou manutenção cancelada). */
    public void devolverEstoque(BigDecimal quantidade) {
        quantidadeEstoque = quantidadeEstoque.add(quantidade);
        ultimaAtualizacaoEstoque = LocalDateTime.now();
    }

    public boolean isEstoqueBaixo() {
        return quantidadeEstoque.compareTo(estoqueMinimo) <= 0;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getFabricante() { return fabricante; }
    public void setFabricante(String fabricante) { this.fabricante = fabricante; }

    public String getUnidade() { return unidade; }
    public void setUnidade(String unidade) { this.unidade = unidade; }

    public BigDecimal getEstoqueMinimo() { return estoqueMinimo; }
    public void setEstoqueMinimo(BigDecimal estoqueMinimo) { this.estoqueMinimo = estoqueMinimo; }

    public BigDecimal getQuantidadeEstoque() { return quantidadeEstoque; }
    public void setQuantidadeEstoque(BigDecimal quantidadeEstoque) { this.quantidadeEstoque = quantidadeEstoque; }

    public String getLocalizacao() { return localizacao; }
    public void setLocalizacao(String localizacao) { this.localizacao = localizacao; }

    public LocalDateTime getUltimaAtualizacaoEstoque() { return ultimaAtualizacaoEstoque; }
    public void setUltimaAtualizacaoEstoque(LocalDateTime ultimaAtualizacaoEstoque) { this.ultimaAtualizacaoEstoque = ultimaAtualizacaoEstoque; }
}
