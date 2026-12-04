package com.manutencao.config;

import com.manutencao.dto.*;
import com.manutencao.model.enums.Prioridade;
import com.manutencao.model.enums.StatusManutencao;
import com.manutencao.model.enums.TipoItem;
import com.manutencao.model.enums.TipoManutencao;
import com.manutencao.repository.UsuarioRepository;
import com.manutencao.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Popula o banco com dados de exemplo na primeira execução (banco vazio), para a API já poder
 * ser demonstrada pelo Swagger. Usa os próprios services, então todas as regras de negócio valem.
 *
 * <p>Ligado por padrão; para desligar, defina {@code app.dados-exemplo=false}
 * (ou a variável de ambiente DADOS_EXEMPLO=false).</p>
 */
@Component
@ConditionalOnProperty(name = "app.dados-exemplo", havingValue = "true")
public class CargaDadosExemplo implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CargaDadosExemplo.class);

    private final UsuarioRepository usuarioRepository;
    private final GestorService gestorService;
    private final OperadorService operadorService;
    private final MecanicoService mecanicoService;
    private final EquipamentoService equipamentoService;
    private final PecaService pecaService;
    private final RegistroHorasService registroHorasService;
    private final ManutencaoService manutencaoService;
    private final ItemManutencaoService itemService;

    public CargaDadosExemplo(UsuarioRepository usuarioRepository, GestorService gestorService,
                             OperadorService operadorService, MecanicoService mecanicoService,
                             EquipamentoService equipamentoService, PecaService pecaService,
                             RegistroHorasService registroHorasService, ManutencaoService manutencaoService,
                             ItemManutencaoService itemService) {
        this.usuarioRepository = usuarioRepository;
        this.gestorService = gestorService;
        this.operadorService = operadorService;
        this.mecanicoService = mecanicoService;
        this.equipamentoService = equipamentoService;
        this.pecaService = pecaService;
        this.registroHorasService = registroHorasService;
        this.manutencaoService = manutencaoService;
        this.itemService = itemService;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            log.info("Banco já possui dados: carga de exemplo ignorada.");
            return;
        }
        LocalDate hoje = LocalDate.now();

        // Usuários
        UsuarioResponse carla = gestorService.criar(
                new GestorRequest("Carla Mendes", "carla.mendes@fazenda.com", "gestor123", true));
        UsuarioResponse joao = operadorService.criar(
                new OperadorRequest("João Pereira", "joao.pereira@fazenda.com", "operador123", "OP-001", true));
        UsuarioResponse ana = operadorService.criar(
                new OperadorRequest("Ana Souza", "ana.souza@fazenda.com", "operador123", "OP-002", true));
        UsuarioResponse roberto = mecanicoService.criar(new MecanicoRequest("Roberto Lima",
                "roberto.lima@fazenda.com", "mecanico123", "Motores diesel", "MEC-2024-001", true));
        UsuarioResponse fernanda = mecanicoService.criar(new MecanicoRequest("Fernanda Rocha",
                "fernanda.rocha@fazenda.com", "mecanico123", "Sistemas hidráulicos", "MEC-2024-002", true));

        // Equipamentos
        EquipamentoResponse trator = equipamentoService.criar(
                new EquipamentoRequest("PAT-0001", "Trator", "John Deere", "6110J", 2021, dec("1240.0")));
        EquipamentoResponse colheitadeira = equipamentoService.criar(
                new EquipamentoRequest("PAT-0002", "Colheitadeira", "Case IH", "Axial-Flow 8250", 2020, dec("3400.5")));
        EquipamentoResponse pulverizador = equipamentoService.criar(
                new EquipamentoRequest("PAT-0003", "Pulverizador", "Jacto", "Uniport 3030", 2022, dec("870.0")));
        equipamentoService.criar(
                new EquipamentoRequest("PAT-0004", "Plantadeira", "Stara", "Princesa 15 linhas", 2019, dec("1530.0")));

        // Peças
        PecaResponse filtroOleo = pecaService.criar(new PecaRequest("FLT-OL-001", "Filtro de óleo do motor",
                "Fleetguard", "UN", dec("5"), dec("20"), "Almoxarifado A - prateleira 2"));
        PecaResponse oleo = pecaService.criar(new PecaRequest("OL-15W40", "Óleo lubrificante 15W40",
                "Lubrax", "L", dec("40"), dec("200"), "Almoxarifado A - tambores"));
        PecaResponse filtroAr = pecaService.criar(new PecaRequest("FLT-AR-001", "Filtro de ar primário",
                "Mann-Filter", "UN", dec("4"), dec("5"), "Almoxarifado A - prateleira 2"));
        pecaService.criar(new PecaRequest("COR-ALT-001", "Correia do alternador",
                "Gates", "UN", dec("2"), dec("3"), "Almoxarifado A - prateleira 5"));
        PecaResponse bico = pecaService.criar(new PecaRequest("BIC-PUL-110", "Bico de pulverização 110-02",
                "Jacto", "UN", dec("20"), dec("60"), "Almoxarifado B"));

        // Horas de operação (somam no horímetro)
        registroHorasService.criar(new RegistroHorasRequest(trator.id(), joao.id(), hoje.minusDays(2), dec("8.0"), "Gradagem do talhão 3", null));
        registroHorasService.criar(new RegistroHorasRequest(trator.id(), joao.id(), hoje.minusDays(1), dec("6.5"), "Transporte de calcário", null));
        registroHorasService.criar(new RegistroHorasRequest(colheitadeira.id(), ana.id(), hoje.minusDays(1), dec("10.0"), "Colheita de soja - talhão 7", null));
        registroHorasService.criar(new RegistroHorasRequest(pulverizador.id(), ana.id(), hoje, dec("4.5"), "Aplicação de herbicida", null));

        // Manutenção 1: preventiva do trator, já concluída
        ManutencaoResponse revisao = manutencaoService.abrir(new ManutencaoRequest(trator.id(), carla.id(), roberto.id(),
                TipoManutencao.PREVENTIVA, "Revisão de 1250 horas: troca de óleo do motor e filtros", hoje, Prioridade.MEDIA, null));
        itemService.adicionar(revisao.id(), new ItemManutencaoRequest(TipoItem.PECA, filtroOleo.id(), null, dec("1"), dec("85.90")));
        itemService.adicionar(revisao.id(), new ItemManutencaoRequest(TipoItem.PECA, oleo.id(), null, dec("15"), dec("32.50")));
        itemService.adicionar(revisao.id(), new ItemManutencaoRequest(TipoItem.PECA, filtroAr.id(), null, dec("1"), dec("140.00")));
        itemService.adicionar(revisao.id(), new ItemManutencaoRequest(TipoItem.SERVICO, null, "Mão de obra - revisão (3h)", dec("3"), dec("120.00")));
        manutencaoService.alterarStatus(revisao.id(), StatusManutencao.EM_ANDAMENTO);
        manutencaoService.alterarStatus(revisao.id(), StatusManutencao.CONCLUIDA);

        // Manutenção 2: corretiva da colheitadeira, em andamento
        ManutencaoResponse trilha = manutencaoService.abrir(new ManutencaoRequest(colheitadeira.id(), ana.id(), fernanda.id(),
                TipoManutencao.CORRETIVA, "Ruído anormal no sistema de trilha durante a colheita", hoje.plusDays(3), Prioridade.ALTA, null));
        itemService.adicionar(trilha.id(), new ItemManutencaoRequest(TipoItem.SERVICO, null, "Diagnóstico do sistema de trilha", dec("1.5"), dec("120.00")));
        manutencaoService.alterarStatus(trilha.id(), StatusManutencao.EM_ANDAMENTO);

        // Manutenção 3: corretiva do pulverizador, aberta e ainda sem mecânico
        ManutencaoResponse bicos = manutencaoService.abrir(new ManutencaoRequest(pulverizador.id(), ana.id(), null,
                TipoManutencao.CORRETIVA, "Bicos entupidos na seção 2 da barra", hoje.plusDays(1), Prioridade.MEDIA, null));
        itemService.adicionar(bicos.id(), new ItemManutencaoRequest(TipoItem.PECA, bico.id(), null, dec("6"), dec("18.50")));

        log.info("Dados de exemplo carregados: 5 usuários, 4 equipamentos, 5 peças, 4 registros de horas e 3 manutenções.");
    }

    private static BigDecimal dec(String valor) {
        return new BigDecimal(valor);
    }
}
