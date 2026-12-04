package com.manutencao.service;

import com.manutencao.dto.PecaRequest;
import com.manutencao.dto.PecaResponse;
import com.manutencao.exception.RecursoNaoEncontradoException;
import com.manutencao.exception.RegraNegocioException;
import com.manutencao.model.Peca;
import com.manutencao.repository.ItemManutencaoRepository;
import com.manutencao.repository.PecaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/** CRUD das peças e consulta de estoque baixo. */
@Service
@Transactional(readOnly = true)
public class PecaService {

    private final PecaRepository pecaRepository;
    private final ItemManutencaoRepository itemManutencaoRepository;

    public PecaService(PecaRepository pecaRepository, ItemManutencaoRepository itemManutencaoRepository) {
        this.pecaRepository = pecaRepository;
        this.itemManutencaoRepository = itemManutencaoRepository;
    }

    public List<PecaResponse> listar() {
        return pecaRepository.findAll(Sort.by("nome")).stream().map(PecaResponse::from).toList();
    }

    /** Peças com quantidade igual ou abaixo do estoque mínimo. */
    public List<PecaResponse> listarEstoqueBaixo() {
        return pecaRepository.findComEstoqueBaixo().stream().map(PecaResponse::from).toList();
    }

    public PecaResponse buscarPorId(Long id) {
        return PecaResponse.from(buscarEntidade(id));
    }

    public Peca buscarEntidade(Long id) {
        return pecaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Peça", id));
    }

    @Transactional
    public PecaResponse criar(PecaRequest dados) {
        Peca peca = new Peca();
        preencher(peca, dados);
        return PecaResponse.from(pecaRepository.save(peca));
    }

    /** Atualiza a peça. Mudar a quantidade em estoque aqui funciona como ajuste de inventário. */
    @Transactional
    public PecaResponse atualizar(Long id, PecaRequest dados) {
        Peca peca = buscarEntidade(id);
        preencher(peca, dados);
        return PecaResponse.from(peca);
    }

    /** Exclui a peça, desde que ela nunca tenha sido usada em uma manutenção. */
    @Transactional
    public void excluir(Long id) {
        Peca peca = buscarEntidade(id);
        if (itemManutencaoRepository.existsByPecaId(id)) {
            throw new RegraNegocioException("A peça " + peca.getCodigo()
                    + " já foi usada em manutenções e não pode ser excluída");
        }
        pecaRepository.delete(peca);
    }

    private void preencher(Peca peca, PecaRequest dados) {
        String codigo = dados.codigo().trim().toUpperCase();
        boolean codigoEmUso = peca.getId() == null
                ? pecaRepository.existsByCodigoIgnoreCase(codigo)
                : pecaRepository.existsByCodigoIgnoreCaseAndIdNot(codigo, peca.getId());
        if (codigoEmUso) {
            throw new RegraNegocioException("Já existe uma peça com o código " + codigo);
        }
        peca.setCodigo(codigo);
        peca.setNome(dados.nome().trim());
        peca.setFabricante(Textos.limparOuNulo(dados.fabricante()));
        peca.setUnidade(dados.unidade().trim().toUpperCase());
        peca.setEstoqueMinimo(dados.estoqueMinimo());
        peca.setLocalizacao(Textos.limparOuNulo(dados.localizacao()));

        // Só registra a data de atualização do estoque quando o saldo realmente muda
        boolean saldoMudou = peca.getId() == null
                || peca.getQuantidadeEstoque().compareTo(dados.quantidadeEstoque()) != 0;
        if (saldoMudou) {
            peca.setQuantidadeEstoque(dados.quantidadeEstoque());
            peca.setUltimaAtualizacaoEstoque(LocalDateTime.now());
        }
    }
}
