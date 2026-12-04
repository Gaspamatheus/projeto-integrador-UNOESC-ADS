package com.manutencao.service;

import com.manutencao.dto.GestorRequest;
import com.manutencao.dto.UsuarioResponse;
import com.manutencao.exception.RecursoNaoEncontradoException;
import com.manutencao.model.Usuario;
import com.manutencao.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** CRUD dos gestores/administradores (usuários com perfil GESTOR). */
@Service
@Transactional(readOnly = true)
public class GestorService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;

    public GestorService(UsuarioRepository usuarioRepository, UsuarioService usuarioService) {
        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
    }

    public List<UsuarioResponse> listar() {
        return usuarioRepository.findGestores().stream().map(UsuarioResponse::from).toList();
    }

    public UsuarioResponse buscarPorId(Long id) {
        return UsuarioResponse.from(buscarEntidade(id));
    }

    public Usuario buscarEntidade(Long id) {
        return usuarioRepository.findGestorById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Gestor", id));
    }

    @Transactional
    public UsuarioResponse criar(GestorRequest dados) {
        Usuario gestor = new Usuario();
        usuarioService.preencherDadosComuns(gestor, dados.nome(), dados.email(), dados.senha(), dados.ativo());
        return UsuarioResponse.from(usuarioRepository.save(gestor));
    }

    @Transactional
    public UsuarioResponse atualizar(Long id, GestorRequest dados) {
        Usuario gestor = buscarEntidade(id);
        usuarioService.preencherDadosComuns(gestor, dados.nome(), dados.email(), dados.senha(), dados.ativo());
        return UsuarioResponse.from(gestor);
    }

    @Transactional
    public void excluir(Long id) {
        usuarioService.excluir(buscarEntidade(id));
    }
}
