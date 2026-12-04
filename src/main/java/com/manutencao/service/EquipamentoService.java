package com.manutencao.service;

import com.manutencao.dto.EquipamentoRequest;
import com.manutencao.dto.EquipamentoResponse;
import com.manutencao.exception.DadosInvalidosException;
import com.manutencao.exception.RecursoNaoEncontradoException;
import com.manutencao.exception.RegraNegocioException;
import com.manutencao.model.EquipamentoAgricola;
import com.manutencao.model.enums.StatusEquipamento;
import com.manutencao.repository.EquipamentoAgricolaRepository;
import com.manutencao.repository.ManutencaoRepository;
import com.manutencao.repository.RegistroHorasOperacaoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/** CRUD dos equipamentos agrícolas. */
@Service
@Transactional(readOnly = true)
public class EquipamentoService {

    private final EquipamentoAgricolaRepository equipamentoRepository;
    private final ManutencaoRepository manutencaoRepository;
    private final RegistroHorasOperacaoRepository registroHorasRepository;

    public EquipamentoService(EquipamentoAgricolaRepository equipamentoRepository,
                              ManutencaoRepository manutencaoRepository,
                              RegistroHorasOperacaoRepository registroHorasRepository) {
        this.equipamentoRepository = equipamentoRepository;
        this.manutencaoRepository = manutencaoRepository;
        this.registroHorasRepository = registroHorasRepository;
    }

    /** Lista os equipamentos, opcionalmente filtrando por status. */
    public List<EquipamentoResponse> listar(StatusEquipamento status) {
        List<EquipamentoAgricola> equipamentos = status == null
                ? equipamentoRepository.findAll(Sort.by("patrimonio"))
                : equipamentoRepository.findByStatusOrderByPatrimonio(status);
        return equipamentos.stream().map(EquipamentoResponse::from).toList();
    }

    public EquipamentoResponse buscarPorId(Long id) {
        return EquipamentoResponse.from(buscarEntidade(id));
    }

    public EquipamentoAgricola buscarEntidade(Long id) {
        return equipamentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Equipamento", id));
    }

    @Transactional
    public EquipamentoResponse criar(EquipamentoRequest dados) {
        EquipamentoAgricola equipamento = new EquipamentoAgricola();
        preencher(equipamento, dados);
        equipamento.setHorimetro(dados.horimetro() != null ? dados.horimetro() : BigDecimal.ZERO);
        equipamento.setStatus(StatusEquipamento.ATIVO);
        return EquipamentoResponse.from(equipamentoRepository.save(equipamento));
    }

    /** Atualiza os dados cadastrais. Horímetro e status não mudam aqui: têm regras próprias. */
    @Transactional
    public EquipamentoResponse atualizar(Long id, EquipamentoRequest dados) {
        EquipamentoAgricola equipamento = buscarEntidade(id);
        preencher(equipamento, dados);
        return EquipamentoResponse.from(equipamento);
    }

    /** Ativa ou inativa o equipamento. EM_MANUTENCAO é controlado apenas pelas manutenções. */
    @Transactional
    public EquipamentoResponse alterarStatus(Long id, StatusEquipamento novoStatus) {
        if (novoStatus == StatusEquipamento.EM_MANUTENCAO) {
            throw new DadosInvalidosException(
                    "O status EM_MANUTENCAO é definido automaticamente ao abrir uma manutenção");
        }
        EquipamentoAgricola equipamento = buscarEntidade(id);
        if (equipamento.getStatus() == StatusEquipamento.EM_MANUTENCAO) {
            throw new RegraNegocioException("O equipamento " + equipamento.getPatrimonio()
                    + " está em manutenção. Conclua ou cancele as manutenções em aberto antes de alterar o status.");
        }
        equipamento.setStatus(novoStatus);
        return EquipamentoResponse.from(equipamento);
    }

    /** Exclui o equipamento, desde que ele ainda não tenha histórico de manutenções ou de horas. */
    @Transactional
    public void excluir(Long id) {
        EquipamentoAgricola equipamento = buscarEntidade(id);
        if (manutencaoRepository.existsByEquipamentoId(id) || registroHorasRepository.existsByEquipamentoId(id)) {
            throw new RegraNegocioException("O equipamento " + equipamento.getPatrimonio()
                    + " possui manutenções ou registros de horas e não pode ser excluído. "
                    + "Inative-o pelo endpoint PATCH /equipamentos/{id}/status.");
        }
        equipamentoRepository.delete(equipamento);
    }

    private void preencher(EquipamentoAgricola equipamento, EquipamentoRequest dados) {
        String patrimonio = dados.patrimonio().trim().toUpperCase();
        boolean patrimonioEmUso = equipamento.getId() == null
                ? equipamentoRepository.existsByPatrimonioIgnoreCase(patrimonio)
                : equipamentoRepository.existsByPatrimonioIgnoreCaseAndIdNot(patrimonio, equipamento.getId());
        if (patrimonioEmUso) {
            throw new RegraNegocioException("Já existe um equipamento com o patrimônio " + patrimonio);
        }
        equipamento.setPatrimonio(patrimonio);
        equipamento.setTipo(dados.tipo().trim());
        equipamento.setMarca(dados.marca().trim());
        equipamento.setModelo(dados.modelo().trim());
        equipamento.setAno(dados.ano());
    }
}
