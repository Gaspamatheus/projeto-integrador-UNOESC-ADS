package com.manutencao.model;

import com.manutencao.exception.RegraNegocioException;
import com.manutencao.model.enums.StatusManutencao;
import com.manutencao.model.enums.TipoItem;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Testes unitários das regras que ficam nas próprias entidades (sem Spring e sem banco). */
class ModeloDominioTest {

    @Test
    void custoTotalDaManutencaoEhASomaDosItens() {
        Manutencao manutencao = new Manutencao();
        manutencao.adicionarItem(item(TipoItem.PECA, "2", "85.90"));    // 171,80
        manutencao.adicionarItem(item(TipoItem.SERVICO, "1.5", "120")); // 180,00

        assertThat(manutencao.getCustoTotal()).isEqualByComparingTo("351.80");

        manutencao.removerItem(manutencao.getItens().get(0));
        assertThat(manutencao.getCustoTotal()).isEqualByComparingTo("180.00");
    }

    @Test
    void baixarEstoqueReduzSaldoEDevolverRepoe() {
        Peca peca = peca("10", "3");

        peca.baixarEstoque(new BigDecimal("4"));
        assertThat(peca.getQuantidadeEstoque()).isEqualByComparingTo("6");
        assertThat(peca.getUltimaAtualizacaoEstoque()).isNotNull();

        peca.devolverEstoque(new BigDecimal("4"));
        assertThat(peca.getQuantidadeEstoque()).isEqualByComparingTo("10");
    }

    @Test
    void naoPermiteBaixarMaisDoQueOSaldo() {
        Peca peca = peca("2", "1");

        assertThatThrownBy(() -> peca.baixarEstoque(new BigDecimal("5")))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Estoque insuficiente");
        assertThat(peca.getQuantidadeEstoque()).isEqualByComparingTo("2"); // saldo não foi alterado
    }

    @Test
    void estoqueBaixoQuandoSaldoChegaAoMinimo() {
        assertThat(peca("5", "5").isEstoqueBaixo()).isTrue();
        assertThat(peca("6", "5").isEstoqueBaixo()).isFalse();
    }

    @Test
    void horimetroNuncaFicaNegativo() {
        EquipamentoAgricola equipamento = new EquipamentoAgricola();
        equipamento.adicionarHoras(new BigDecimal("3.5"));
        equipamento.removerHoras(new BigDecimal("10"));

        assertThat(equipamento.getHorimetro()).isEqualByComparingTo("0");
    }

    @Test
    void fluxoDeStatusDaManutencao() {
        assertThat(StatusManutencao.ABERTA.podeMudarPara(StatusManutencao.EM_ANDAMENTO)).isTrue();
        assertThat(StatusManutencao.ABERTA.podeMudarPara(StatusManutencao.CANCELADA)).isTrue();
        assertThat(StatusManutencao.EM_ANDAMENTO.podeMudarPara(StatusManutencao.CONCLUIDA)).isTrue();

        assertThat(StatusManutencao.ABERTA.podeMudarPara(StatusManutencao.CONCLUIDA)).isFalse();
        assertThat(StatusManutencao.CONCLUIDA.podeMudarPara(StatusManutencao.CANCELADA)).isFalse();
        assertThat(StatusManutencao.CANCELADA.podeMudarPara(StatusManutencao.ABERTA)).isFalse();
    }

    private static ItemManutencao item(TipoItem tipo, String quantidade, String valorUnitario) {
        ItemManutencao item = new ItemManutencao();
        item.setTipoItem(tipo);
        item.setQuantidade(new BigDecimal(quantidade));
        item.setValorUnitario(new BigDecimal(valorUnitario));
        return item;
    }

    private static Peca peca(String saldo, String minimo) {
        Peca peca = new Peca();
        peca.setCodigo("TESTE-01");
        peca.setUnidade("UN");
        peca.setQuantidadeEstoque(new BigDecimal(saldo));
        peca.setEstoqueMinimo(new BigDecimal(minimo));
        return peca;
    }
}
