package com.manutencao.service;

import com.manutencao.dto.MecanicoRequest;
import com.manutencao.dto.UsuarioResponse;
import com.manutencao.exception.RecursoNaoEncontradoException;
import com.manutencao.exception.RegraNegocioException;
import com.manutencao.model.Mecanico;
import com.manutencao.repository.MecanicoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** CRUD dos mecânicos. */
@Service
@Transactional(readOnly = true)
public class MecanicoService {

    private final MecanicoRepository mecanicoRepository;
    private final UsuarioService usuarioService;

    public MecanicoService(MecanicoRepository mecanicoRepository, UsuarioService usuarioService) {
        this.mecanicoRepository = mecanicoRepository;
        this.usuarioService = usuarioService;
    }

    public List<UsuarioResponse> listar() {
        return mecanicoRepository.findAll(Sort.by("nome")).stream().map(UsuarioResponse::from).toList();
    }

    public UsuarioResponse buscarPorId(Long id) {
        return UsuarioResponse.from(buscarEntidade(id));
    }

    public Mecanico buscarEntidade(Long id) {
        return mecanicoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Mecânico", id));
    }

    public Mecanico buscarAtivo(Long id) {
        Mecanico mecanico = buscarEntidade(id);
        usuarioService.garantirAtivo(mecanico);
        return mecanico;
    }

    @Transactional
    public UsuarioResponse criar(MecanicoRequest dados) {
        Mecanico mecanico = new Mecanico();
        preencher(mecanico, dados);
        return UsuarioResponse.from(mecanicoRepository.save(mecanico));
    }

    @Transactional
    public UsuarioResponse atualizar(Long id, MecanicoRequest dados) {
        Mecanico mecanico = buscarEntidade(id);
        preencher(mecanico, dados);
        return UsuarioResponse.from(mecanico);
    }

    @Transactional
    public void excluir(Long id) {
        usuarioService.excluir(buscarEntidade(id));
    }

    private void preencher(Mecanico mecanico, MecanicoRequest dados) {
        String registro = dados.registroProfissional().trim().toUpperCase();
        boolean registroEmUso = mecanico.getId() == null
                ? mecanicoRepository.existsByRegistroProfissionalIgnoreCase(registro)
                : mecanicoRepository.existsByRegistroProfissionalIgnoreCaseAndIdNot(registro, mecanico.getId());
        if (registroEmUso) {
            throw new RegraNegocioException("Já existe um mecânico com o registro profissional " + registro);
        }
        usuarioService.preencherDadosComuns(mecanico, dados.nome(), dados.email(), dados.senha(), dados.ativo());
        mecanico.setRegistroProfissional(registro);
        mecanico.setEspecialidade(Textos.limparOuNulo(dados.especialidade()));
    }
}
