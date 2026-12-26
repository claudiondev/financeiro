package com.claudio.financeiro;

import com.claudio.financeiro.repository.GastoRepository;
import com.claudio.financeiro.repository.SalarioRepository;
import com.claudio.financeiro.service.EvolucaoService;
import com.claudio.financeiro.service.GastoFixoService;
import com.claudio.financeiro.service.RelatorioService;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

/** 31/12 às 22h em Recife já é 1º de janeiro no servidor (UTC): vale o dia do Brasil. */
class FusoNasRegrasTest {

    private static final Clock VIRADA_DO_ANO =
            Clock.fixed(Instant.parse("2027-01-01T01:00:00Z"), ZoneId.of("America/Recife"));

    private final GastoRepository gastoRepository = mock(GastoRepository.class);
    private final SalarioRepository salarioRepository = mock(SalarioRepository.class);
    private final GastoFixoService gastoFixoService = mock(GastoFixoService.class);

    @Test
    void resumoDeveContinuarEmDezembro() {
        new RelatorioService(gastoRepository, salarioRepository, gastoFixoService, VIRADA_DO_ANO)
                .calcularResumo(1L);

        verify(gastoRepository).findByFiltros(1L, null, 12, 2026);
    }

    @Test
    void evolucaoDeveTerminarEmDezembro() {
        var evolucao = new EvolucaoService(gastoRepository, salarioRepository, gastoFixoService, VIRADA_DO_ANO)
                .getEvolucaoMensal(1L, 3);

        var ultimo = evolucao.get(evolucao.size() - 1);
        assertEquals(12, ultimo.getMes());
        assertEquals(2026, ultimo.getAno());
    }
}
