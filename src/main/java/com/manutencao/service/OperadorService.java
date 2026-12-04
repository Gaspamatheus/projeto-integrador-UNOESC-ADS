package com.manutencao.service;

import com.manutencao.dto.OperadorRequest;
import com.manutencao.dto.UsuarioResponse;
import com.manutencao.exception.RecursoNaoEncontradoException;
import com.manutencao.exception.RegraNegocioException;
import com.manutencao.model.Operador;
import com.manutencao.repository.OperadorRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** CRUD dos operadores de máquinas. */
@Service
@Transactional(readOnly = true)
public class OperadorService {

    private final OperadorRepository operadorRepository;
    private final UsuarioService usuarioService;

    public OperadorService(OperadorRepository operadorRepository, UsuarioService usuarioService) {
        this.operadorRepository = operadorRepository;
        this.usuarioService = usuarioService;
    }

    public List<UsuarioResponse> listar() {
        return operadorRepository.findAll(Sort.by("nome")).stream().map(UsuarioResponse::from).toList();
    }

    public UsuarioResponse buscarPorId(Long id) {
        return UsuarioResponse.from(buscarEntidade(id));
    }

    public Operador buscarEntidade(Long id) {
        return operadorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Operador", id));
    }

    public Operador buscarAtivo(Long id) {
        Operador operador = buscarEntidade(id);
        usuarioService.garantirAtivo(operador);
        return operador;
    }

    @Transactional
    public UsuarioResponse criar(OperadorRequest dados) {
        Operador operador = new Operador();
        preencher(operador, dados);
        return UsuarioResponse.from(operadorRepository.save(operador));
    }

    @Transactional
    public UsuarioResponse atualizar(Long id, OperadorRequest dados) {
        Operador operador = buscarEntidade(id);
        preencher(operador, dados);
        return UsuarioResponse.from(operador);
    }

    @Transactional
    public void excluir(Long id) {
        usuarioService.excluir(buscarEntidade(id));
    }

    private void preencher(Operador operador, OperadorRequest dados) {
        String matricula = dados.matricula().trim().toUpperCase();
        boolean matriculaEmUso = operador.getId() == null
                ? operadorRepository.existsByMatriculaIgnoreCase(matricula)
                : operadorRepository.existsByMatriculaIgnoreCaseAndIdNot(matricula, operador.getId());
        if (matriculaEmUso) {
            throw new RegraNegocioException("Já existe um operador com a matrícula " + matricula);
        }
        usuarioService.preencherDadosComuns(operador, dados.nome(), dados.email(), dados.senha(), dados.ativo());
        operador.setMatricula(matricula);
    }
}
