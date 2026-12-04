package com.manutencao.controller;

import com.manutencao.dto.RelatorioManutencaoResponse;
import com.manutencao.service.RelatorioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/relatorios")
@Tag(name = "Relatórios", description = "Relatórios calculados a partir das manutenções registradas")
public class RelatorioController {

    private final RelatorioService service;

    public RelatorioController(RelatorioService service) {
        this.service = service;
    }

    @GetMapping("/manutencoes")
    @Operation(summary = "Relatório de manutenções por período",
            description = "Considera as manutenções abertas entre as datas informadas (inclusive). Traz totais por "
                    + "status, por tipo e por equipamento, além da lista de manutenções. O custo total ignora as canceladas.")
    public RelatorioManutencaoResponse manutencoes(
            @Parameter(description = "Data inicial (aaaa-mm-dd)", example = "2026-01-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @Parameter(description = "Data final (aaaa-mm-dd)", example = "2026-12-31")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
        return service.gerarRelatorioManutencoes(inicio, fim);
    }
}
