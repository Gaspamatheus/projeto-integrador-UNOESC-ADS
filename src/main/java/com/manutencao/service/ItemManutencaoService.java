package com.manutencao.service;

import com.manutencao.dto.ItemManutencaoRequest;
import com.manutencao.dto.ItemManutencaoResponse;
import com.manutencao.exception.DadosInvalidosException;
import com.manutencao.exception.RecursoNaoEncontradoException;
import com.manutencao.model.ItemManutencao;
import com.manutencao.model.Manutencao;
import com.manutencao.model.Peca;
import com.manutencao.model.enums.TipoItem;
import com.manutencao.repository.ItemManutencaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Itens (peças e serviços) de uma manutenção.
 * <ul>
 *   <li>Item do tipo PECA baixa a quantidade do estoque; editar ou remover o item devolve o saldo.</li>
 *   <li>Toda mudança recalcula o custo total da manutenção.</li>
 *   <li>Manutenções concluídas ou canceladas não aceitam mudanças nos itens.</li>
 * </ul>
 */
@Service
@Transactional(readOnly = true)
public class ItemManutencaoService {

    private final ItemManutencaoRepository itemRepository;
    private final ManutencaoService manutencaoService;
    private final PecaService pecaService;

    public ItemManutencaoService(ItemManutencaoRepository itemRepository,
                                 ManutencaoService manutencaoService,
                                 PecaService pecaService) {
        this.itemRepository = itemRepository;
        this.manutencaoService = manutencaoService;
        this.pecaService = pecaService;
    }

    public List<ItemManutencaoResponse> listar(Long manutencaoId) {
        return manutencaoService.buscarEntidade(manutencaoId).getItens().stream()
                .map(ItemManutencaoResponse::from)
                .toList();
    }

    public ItemManutencaoResponse buscarPorId(Long manutencaoId, Long itemId) {
        return ItemManutencaoResponse.from(buscarItem(manutencaoService.buscarEntidade(manutencaoId), itemId));
    }

    @Transactional
    public ItemManutencaoResponse adicionar(Long manutencaoId, ItemManutencaoRequest dados) {
        Manutencao manutencao = manutencaoService.buscarEntidade(manutencaoId);
        manutencaoService.garantirNaoFinalizada(manutencao);

        ItemManutencao item = new ItemManutencao();
        aplicar(item, dados);
        manutencao.adicionarItem(item);
        return ItemManutencaoResponse.from(itemRepository.save(item));
    }

    @Transactional
    public ItemManutencaoResponse atualizar(Long manutencaoId, Long itemId, ItemManutencaoRequest dados) {
        Manutencao manutencao = manutencaoService.buscarEntidade(manutencaoId);
        manutencaoService.garantirNaoFinalizada(manutencao);
        ItemManutencao item = buscarItem(manutencao, itemId);

        devolverAoEstoque(item); // desfaz a baixa antiga; aplicar() faz a nova
        aplicar(item, dados);
        manutencao.recalcularCustoTotal();
        return ItemManutencaoResponse.from(item);
    }

    @Transactional
    public void remover(Long manutencaoId, Long itemId) {
        Manutencao manutencao = manutencaoService.buscarEntidade(manutencaoId);
        manutencaoService.garantirNaoFinalizada(manutencao);
        ItemManutencao item = buscarItem(manutencao, itemId);

        devolverAoEstoque(item);
        manutencao.removerItem(item);
    }

    /** Valida o item conforme o tipo e, se for peça, baixa a quantidade do estoque. */
    private void aplicar(ItemManutencao item, ItemManutencaoRequest dados) {
        if (dados.tipoItem() == TipoItem.PECA) {
            if (dados.pecaId() == null) {
                throw new DadosInvalidosException("Itens do tipo PECA precisam informar o pecaId");
            }
            Peca peca = pecaService.buscarEntidade(dados.pecaId());
            peca.baixarEstoque(dados.quantidade());
            item.setPeca(peca);
            item.setDescricao(Textos.vazio(dados.descricao()) ? peca.getNome() : dados.descricao().trim());
        } else {
            if (dados.pecaId() != null) {
                throw new DadosInvalidosException("Itens do tipo SERVICO não podem informar pecaId");
            }
            if (Textos.vazio(dados.descricao())) {
                throw new DadosInvalidosException("Informe a descrição do serviço (ex.: \"Mão de obra - 2h\")");
            }
            item.setPeca(null);
            item.setDescricao(dados.descricao().trim());
        }
        item.setTipoItem(dados.tipoItem());
        item.setQuantidade(dados.quantidade());
        item.setValorUnitario(dados.valorUnitario());
    }

    private void devolverAoEstoque(ItemManutencao item) {
        if (item.getTipoItem() == TipoItem.PECA) {
            item.getPeca().devolverEstoque(item.getQuantidade());
        }
    }

    /** Busca o item dentro da manutenção informada (um item de outra manutenção retorna 404). */
    private ItemManutencao buscarItem(Manutencao manutencao, Long itemId) {
        return manutencao.getItens().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Item da manutenção " + manutencao.getId(), itemId));
    }
}
