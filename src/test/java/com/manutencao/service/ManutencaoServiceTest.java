package com.manutencao.service;

import com.manutencao.dto.ManutencaoRequest;
import com.manutencao.dto.ManutencaoResponse;
import com.manutencao.exception.RegraNegocioException;
import com.manutencao.model.*;
import com.manutencao.model.enums.*;
import com.manutencao.repository.ManutencaoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Testes unitários do {@link ManutencaoService}: as dependências (repositório e outros services)
 * são simuladas com Mockito, então apenas as regras deste service são exercitadas.
 */
@ExtendWith(MockitoExtension.class)
class ManutencaoServiceTest {

    @Mock
    private ManutencaoRepository manutencaoRepository;
    @Mock
    private EquipamentoService equipamentoService;
    @Mock
    private UsuarioService usuarioService;
    @Mock
    private MecanicoService mecanicoService;
    @Mock
    private NotificacaoService notificacaoService;

    @InjectMocks
    private ManutencaoService service;

    private EquipamentoAgricola trator;
    private Usuario gestor;
    private Mecanico mecanico;

    @BeforeEach
    void setUp() {
        trator = new EquipamentoAgricola();
        trator.setId(1L);
        trator.setPatrimonio("PAT-0001");
        trator.setModelo("6110J");
        trator.setStatus(StatusEquipamento.ATIVO);

        gestor = new Usuario();
        gestor.setId(10L);
        gestor.setNome("Carla");

        mecanico = new Mecanico();
        mecanico.setId(20L);
        mecanico.setNome("Roberto");
    }

    @Test
    void abrirColocaEquipamentoEmManutencaoENotificaMecanico() {
        when(equipamentoService.buscarEntidade(1L)).thenReturn(trator);
        when(usuarioService.buscarAtivo(10L)).thenReturn(gestor);
        when(mecanicoService.buscarAtivo(20L)).thenReturn(mecanico);
        when(manutencaoRepository.save(any(Manutencao.class))).thenAnswer(inv -> {
            Manutencao m = inv.getArgument(0);
            m.setId(100L);
            return m;
        });

        ManutencaoResponse resposta = service.abrir(new ManutencaoRequest(1L, 10L, 20L,
                TipoManutencao.PREVENTIVA, "Troca de óleo", LocalDate.now(), Prioridade.MEDIA, null));

        assertThat(resposta.status()).isEqualTo(StatusManutencao.ABERTA);
        assertThat(resposta.dataAbertura()).isNotNull();
        assertThat(resposta.custoTotal()).isEqualByComparingTo("0");
        assertThat(trator.getStatus()).isEqualTo(StatusEquipamento.EM_MANUTENCAO);
        verify(notificacaoService).notificar(eq(mecanico), any(Manutencao.class),
                eq(TipoNotificacao.MANUTENCAO_ATRIBUIDA), contains("PAT-0001"));
    }

    @Test
    void naoAbreManutencaoParaEquipamentoInativo() {
        trator.setStatus(StatusEquipamento.INATIVO);
        when(equipamentoService.buscarEntidade(1L)).thenReturn(trator);

        assertThatThrownBy(() -> service.abrir(new ManutencaoRequest(1L, 10L, null,
                TipoManutencao.CORRETIVA, "Falha", null, Prioridade.ALTA, null)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("inativo");
        verify(manutencaoRepository, never()).save(any());
    }

    @Test
    void naoIniciaManutencaoSemMecanico() {
        Manutencao manutencao = manutencao(StatusManutencao.ABERTA, null);
        when(manutencaoRepository.findById(100L)).thenReturn(Optional.of(manutencao));

        assertThatThrownBy(() -> service.alterarStatus(100L, StatusManutencao.EM_ANDAMENTO))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("mecânico");
        assertThat(manutencao.getStatus()).isEqualTo(StatusManutencao.ABERTA);
    }

    @Test
    void naoPulaDeAbertaDiretoParaConcluida() {
        when(manutencaoRepository.findById(100L))
                .thenReturn(Optional.of(manutencao(StatusManutencao.ABERTA, mecanico)));

        assertThatThrownBy(() -> service.alterarStatus(100L, StatusManutencao.CONCLUIDA))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("ABERTA para CONCLUIDA");
    }

    @Test
    void concluirRegistraDataLiberaEquipamentoENotificaSolicitante() {
        Manutencao manutencao = manutencao(StatusManutencao.EM_ANDAMENTO, mecanico);
        when(manutencaoRepository.findById(100L)).thenReturn(Optional.of(manutencao));
        when(manutencaoRepository.existsByEquipamentoIdAndStatusInAndIdNot(eq(1L), anyCollection(), eq(100L)))
                .thenReturn(false);

        service.alterarStatus(100L, StatusManutencao.CONCLUIDA);

        assertThat(manutencao.getStatus()).isEqualTo(StatusManutencao.CONCLUIDA);
        assertThat(manutencao.getDataConclusao()).isNotNull();
        assertThat(trator.getStatus()).isEqualTo(StatusEquipamento.ATIVO);
        verify(notificacaoService).notificar(eq(gestor), eq(manutencao),
                eq(TipoNotificacao.MANUTENCAO_CONCLUIDA), contains("concluída"));
    }

    @Test
    void equipamentoContinuaEmManutencaoSeHouverOutraEmAberto() {
        Manutencao manutencao = manutencao(StatusManutencao.EM_ANDAMENTO, mecanico);
        when(manutencaoRepository.findById(100L)).thenReturn(Optional.of(manutencao));
        when(manutencaoRepository.existsByEquipamentoIdAndStatusInAndIdNot(eq(1L), anyCollection(), eq(100L)))
                .thenReturn(true);

        service.alterarStatus(100L, StatusManutencao.CONCLUIDA);

        assertThat(trator.getStatus()).isEqualTo(StatusEquipamento.EM_MANUTENCAO);
    }

    @Test
    void cancelarDevolvePecasAoEstoque() {
        Peca filtro = new Peca();
        filtro.setQuantidadeEstoque(new BigDecimal("8"));
        ItemManutencao item = new ItemManutencao();
        item.setTipoItem(TipoItem.PECA);
        item.setPeca(filtro);
        item.setQuantidade(new BigDecimal("2"));
        item.setValorUnitario(new BigDecimal("50"));

        Manutencao manutencao = manutencao(StatusManutencao.EM_ANDAMENTO, mecanico);
        manutencao.adicionarItem(item);
        when(manutencaoRepository.findById(100L)).thenReturn(Optional.of(manutencao));

        service.alterarStatus(100L, StatusManutencao.CANCELADA);

        assertThat(filtro.getQuantidadeEstoque()).isEqualByComparingTo("10");
        assertThat(manutencao.getStatus()).isEqualTo(StatusManutencao.CANCELADA);
        verify(notificacaoService).notificar(eq(gestor), eq(manutencao),
                eq(TipoNotificacao.MANUTENCAO_CANCELADA), anyString());
    }

    @Test
    void naoExcluiManutencaoConcluida() {
        when(manutencaoRepository.findById(100L))
                .thenReturn(Optional.of(manutencao(StatusManutencao.CONCLUIDA, mecanico)));

        assertThatThrownBy(() -> service.excluir(100L))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("histórico");
        verify(manutencaoRepository, never()).delete(any());
    }

    /** Monta uma manutenção do trator em EM_MANUTENCAO, aberta pelo gestor. */
    private Manutencao manutencao(StatusManutencao status, Mecanico responsavel) {
        trator.setStatus(StatusEquipamento.EM_MANUTENCAO);
        Manutencao m = new Manutencao();
        m.setId(100L);
        m.setEquipamento(trator);
        m.setSolicitante(gestor);
        m.setMecanico(responsavel);
        m.setTipo(TipoManutencao.CORRETIVA);
        m.setDescricao("Vazamento hidráulico");
        m.setPrioridade(Prioridade.ALTA);
        m.setStatus(status);
        m.setDataAbertura(LocalDateTime.now().minusDays(1));
        return m;
    }
}
