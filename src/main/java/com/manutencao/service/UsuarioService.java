package com.manutencao.service;

import com.manutencao.dto.UsuarioResponse;
import com.manutencao.exception.CredenciaisInvalidasException;
import com.manutencao.exception.DadosInvalidosException;
import com.manutencao.exception.RecursoNaoEncontradoException;
import com.manutencao.exception.RegraNegocioException;
import com.manutencao.model.Usuario;
import com.manutencao.model.enums.Perfil;
import com.manutencao.repository.ManutencaoRepository;
import com.manutencao.repository.NotificacaoRepository;
import com.manutencao.repository.RegistroHorasOperacaoRepository;
import com.manutencao.repository.UsuarioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Regras comuns a todos os usuários (consulta geral, e-mail único, hash de senha, exclusão).
 * O cadastro de cada perfil fica em {@link GestorService}, {@link OperadorService} e {@link MecanicoService}.
 */
@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final ManutencaoRepository manutencaoRepository;
    private final RegistroHorasOperacaoRepository registroHorasRepository;
    private final NotificacaoRepository notificacaoRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          ManutencaoRepository manutencaoRepository,
                          RegistroHorasOperacaoRepository registroHorasRepository,
                          NotificacaoRepository notificacaoRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.manutencaoRepository = manutencaoRepository;
        this.registroHorasRepository = registroHorasRepository;
        this.notificacaoRepository = notificacaoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /** Lista todos os usuários, opcionalmente filtrando por perfil. */
    public List<UsuarioResponse> listar(Perfil perfil) {
        return usuarioRepository.findAll(Sort.by("nome")).stream()
                .filter(u -> perfil == null || u.getPerfil() == perfil)
                .map(UsuarioResponse::from)
                .toList();
    }

    public UsuarioResponse buscarPorId(Long id) {
        return UsuarioResponse.from(buscarEntidade(id));
    }

    public Usuario buscarEntidade(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário", id));
    }

    /**
     * Confere e-mail e senha para o login do app. A mesma mensagem é usada para e-mail
     * inexistente e senha errada, para não revelar quais e-mails estão cadastrados.
     */
    public UsuarioResponse autenticar(String email, String senha) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email.trim())
                .filter(u -> passwordEncoder.matches(senha, u.getSenha()))
                .orElseThrow(() -> new CredenciaisInvalidasException("E-mail ou senha inválidos"));
        if (!usuario.isAtivo()) {
            throw new CredenciaisInvalidasException("Usuário desativado. Procure o gestor.");
        }
        return UsuarioResponse.from(usuario);
    }

    /** Busca o usuário e garante que ele está ativo. */
    public Usuario buscarAtivo(Long id) {
        Usuario usuario = buscarEntidade(id);
        garantirAtivo(usuario);
        return usuario;
    }

    /** Usuários inativos não podem abrir manutenções, executá-las nem lançar horas. */
    public void garantirAtivo(Usuario usuario) {
        if (!usuario.isAtivo()) {
            throw new RegraNegocioException("O usuário " + usuario.getNome() + " está inativo");
        }
    }

    /**
     * Valida e copia os dados comuns a todos os perfis: nome, e-mail (único), senha (gravada
     * como hash BCrypt) e situação. {@code ativo} nulo mantém o valor atual (true em um cadastro novo).
     * A senha é obrigatória no cadastro; na edição, senha vazia mantém a atual.
     */
    public void preencherDadosComuns(Usuario usuario, String nome, String email, String senha, Boolean ativo) {
        String emailNormalizado = email.trim().toLowerCase();
        boolean emailEmUso = usuario.getId() == null
                ? usuarioRepository.existsByEmailIgnoreCase(emailNormalizado)
                : usuarioRepository.existsByEmailIgnoreCaseAndIdNot(emailNormalizado, usuario.getId());
        if (emailEmUso) {
            throw new RegraNegocioException("Já existe um usuário com o e-mail " + emailNormalizado);
        }
        boolean semSenha = Textos.vazio(senha);
        if (semSenha && usuario.getId() == null) {
            throw new DadosInvalidosException("A senha é obrigatória no cadastro");
        }
        usuario.setNome(nome.trim());
        usuario.setEmail(emailNormalizado);
        if (!semSenha) {
            usuario.setSenha(passwordEncoder.encode(senha));
        }
        if (ativo != null) {
            usuario.setAtivo(ativo);
        }
    }

    /**
     * Exclui o usuário e as notificações dele. Usuários que já participaram de manutenções ou
     * lançaram horas fazem parte do histórico: nesse caso a exclusão é recusada e a saída é desativá-los.
     */
    @Transactional
    public void excluir(Usuario usuario) {
        Long id = usuario.getId();
        boolean possuiHistorico = manutencaoRepository.existsBySolicitanteId(id)
                || manutencaoRepository.existsByMecanicoId(id)
                || registroHorasRepository.existsByOperadorId(id);
        if (possuiHistorico) {
            throw new RegraNegocioException("O usuário " + usuario.getNome()
                    + " possui manutenções ou registros de horas vinculados e não pode ser excluído. "
                    + "Desative-o enviando \"ativo\": false na edição.");
        }
        notificacaoRepository.excluirPorUsuario(id);
        usuarioRepository.delete(usuario);
    }
}
