package com.manutencao.service;

import com.manutencao.dto.RegistroHorasRequest;
import com.manutencao.dto.RegistroHorasResponse;
import com.manutencao.exception.RecursoNaoEncontradoException;
import com.manutencao.exception.RegraNegocioException;
import com.manutencao.model.EquipamentoAgricola;
import com.manutencao.model.Operador;
import com.manutencao.model.RegistroHorasOperacao;
import com.manutencao.model.enums.StatusEquipamento;
import com.manutencao.repository.RegistroHorasOperacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * CRUD dos registros de horas de operação.
 * Cada lançamento soma as horas ao horímetro do equipamento; correções e exclusões desfazem o valor antigo.
 */
@Service
@Transactional(readOnly = true)
public class RegistroHorasService {

    private final RegistroHorasOperacaoRepository registroRepository;
    private final EquipamentoService equipamentoService;
    private final OperadorService operadorService;

    public RegistroHorasService(RegistroHorasOperacaoRepository registroRepository,
                                EquipamentoService equipamentoService,
                                OperadorService operadorService) {
        this.registroRepository = registroRepository;
        this.equipamentoService = equipamentoService;
        this.operadorService = operadorService;
    }

    /** Lista os registros, opcionalmente filtrando por equipamento e/ou operador. */
    public List<RegistroHorasResponse> listar(Long equipamentoId, Long operadorId) {
        return registroRepository.buscarComFiltros(equipamentoId, operadorId).stream()
                .map(RegistroHorasResponse::from)
                .toList();
    }

    public RegistroHorasResponse buscarPorId(Long id) {
        return RegistroHorasResponse.from(buscarEntidade(id));
    }

    public RegistroHorasOperacao buscarEntidade(Long id) {
        return registroRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Registro de horas", id));
    }

    /**
     * Lança as horas. Se o app reenviar um lançamento que já chegou (mesmo {@code idCliente}),
     * devolve o registro existente sem somar as horas de novo.
     */
    @Transactional
    public RegistroHorasResponse criar(RegistroHorasRequest dados) {
        String idCliente = Textos.limparOuNulo(dados.idCliente());
        if (idCliente != null) {
            Optional<RegistroHorasOperacao> existente = registroRepository.findByIdCliente(idCliente);
            if (existente.isPresent()) {
                return RegistroHorasResponse.from(existente.get());
            }
        }
        RegistroHorasOperacao registro = new RegistroHorasOperacao();
        aplicar(registro, dados);
        registro.setIdCliente(idCliente);
        return RegistroHorasResponse.from(registroRepository.save(registro));
    }

    @Transactional
    public RegistroHorasResponse atualizar(Long id, RegistroHorasRequest dados) {
        RegistroHorasOperacao registro = buscarEntidade(id);
        // desfaz o lançamento antigo antes de aplicar o novo (o equipamento pode até ter mudado)
        registro.getEquipamento().removerHoras(registro.getHoras());
        aplicar(registro, dados);
        return RegistroHorasResponse.from(registro);
    }

    @Transactional
    public void excluir(Long id) {
        RegistroHorasOperacao registro = buscarEntidade(id);
        registro.getEquipamento().removerHoras(registro.getHoras());
        registroRepository.delete(registro);
    }

    private void aplicar(RegistroHorasOperacao registro, RegistroHorasRequest dados) {
        EquipamentoAgricola equipamento = equipamentoService.buscarEntidade(dados.equipamentoId());
        if (equipamento.getStatus() == StatusEquipamento.INATIVO) {
            throw new RegraNegocioException("O equipamento " + equipamento.getPatrimonio()
                    + " está inativo e não pode receber horas de operação");
        }
        Operador operador = operadorService.buscarAtivo(dados.operadorId());

        equipamento.adicionarHoras(dados.horas());
        registro.setEquipamento(equipamento);
        registro.setOperador(operador);
        registro.setData(dados.data());
        registro.setHoras(dados.horas());
        registro.setObservacao(Textos.limparOuNulo(dados.observacao()));
    }
}
