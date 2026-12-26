package com.claudio.financeiro;

import com.claudio.financeiro.repository.GastoRepository;
import com.claudio.financeiro.service.ContasAtrasadasService;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.mockito.Mockito.*;

class ContasAtrasadasServiceTest {

    private final GastoRepository gastoRepository = mock(GastoRepository.class);

    @Test
    void deveBuscarPendenciasAnterioresAoPrimeiroDiaDoMes() {
        servicoEm("2027-01-01T03:30:00Z").listar(1L);

        verify(gastoRepository).findByUsuarioIdAndPagoFalseAndDataBeforeOrderByDataAsc(1L, LocalDate.of(2027, 1, 1));
    }

    // 01h UTC do dia 1º ainda é 22h do dia 31 em Recife
    @Test
    void deveConsiderarOFusoDoBrasilNaViradaDoMes() {
        servicoEm("2027-01-01T01:00:00Z").listar(1L);

        verify(gastoRepository).findByUsuarioIdAndPagoFalseAndDataBeforeOrderByDataAsc(1L, LocalDate.of(2026, 12, 1));
    }

    private ContasAtrasadasService servicoEm(String instante) {
        Clock relogio = Clock.fixed(Instant.parse(instante), ZoneId.of("America/Recife"));
        return new ContasAtrasadasService(gastoRepository, relogio);
    }
}
