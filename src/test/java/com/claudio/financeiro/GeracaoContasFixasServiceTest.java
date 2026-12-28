package com.claudio.financeiro;

import com.claudio.financeiro.model.CategoriaGasto;
import com.claudio.financeiro.model.Gasto;
import com.claudio.financeiro.model.GastoFixo;
import com.claudio.financeiro.model.Usuario;
import com.claudio.financeiro.repository.GastoFixoRepository;
import com.claudio.financeiro.repository.GastoRepository;
import com.claudio.financeiro.service.GeracaoContasFixasService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class GeracaoContasFixasServiceTest {

    private final GastoFixoRepository gastoFixoRepository = mock(GastoFixoRepository.class);
    private final GastoRepository gastoRepository = mock(GastoRepository.class);

    // "Hoje" é fevereiro de 2026 em todos os testes
    private final GeracaoContasFixasService servico = new GeracaoContasFixasService(gastoFixoRepository,
            gastoRepository, Clock.fixed(Instant.parse("2026-02-10T12:00:00Z"), ZoneId.of("America/Recife")));

    @Test
    void deveGerarPendenteNoMesCorrente() {
        GastoFixo fixo = fixo(5);

        servico.garantirGastosDoMesGerados(1L, 2, 2026);

        Gasto salvo = gastoSalvo();
        assertFalse(salvo.isPago());
        assertEquals(fixo, salvo.getGastoFixo());
        assertEquals(LocalDate.of(2026, 2, 5), salvo.getData());
    }

    @Test
    void deveAjustarDiaDeVencimentoEmMesCurto() {
        fixo(31);

        servico.garantirGastosDoMesGerados(1L, 2, 2026);

        assertEquals(LocalDate.of(2026, 2, 28), gastoSalvo().getData());
    }

    @Test
    void naoDeveGerarMesPassado() {
        servico.garantirGastosDoMesGerados(1L, 1, 2026);

        verifyNoInteractions(gastoFixoRepository, gastoRepository);
    }

    @Test
    void naoDeveGerarMesFuturo() {
        servico.garantirGastosDoMesGerados(1L, 3, 2026);

        verifyNoInteractions(gastoFixoRepository, gastoRepository);
    }

    @Test
    void naoDeveDuplicarOQueJaFoiGerado() {
        fixo(5);
        when(gastoRepository.existsByGastoFixoIdAndDataBetween(10L, LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28)))
                .thenReturn(true);

        servico.garantirGastosDoMesGerados(1L, 2, 2026);

        verify(gastoRepository, never()).save(any());
    }

    @Test
    void naoDeveGerarComVencimentoAnteriorADataDeInicio() {
        fixo(5).setDataInicio(LocalDate.of(2026, 2, 20));

        servico.garantirGastosDoMesGerados(1L, 2, 2026);

        verify(gastoRepository, never()).save(any());
    }

    @Test
    void naoDeveGerarQuandoFinanciamentoJaAtingiuOTotal() {
        fixo(5).setTotalParcelas(3);
        when(gastoRepository.countByGastoFixoId(10L)).thenReturn(3L);

        servico.garantirGastosDoMesGerados(1L, 2, 2026);

        verify(gastoRepository, never()).save(any());
    }

    @Test
    void devePreencherOsMesesEmQueOAppNaoFoiAberto() {
        GastoFixo fixo = fixo(5);
        fixo.setGeradoAte(LocalDate.of(2025, 11, 1));

        servico.garantirGastosDoMesGerados(1L, 2, 2026);

        ArgumentCaptor<Gasto> captor = ArgumentCaptor.forClass(Gasto.class);
        verify(gastoRepository, times(3)).save(captor.capture());
        assertEquals(List.of(LocalDate.of(2025, 12, 5), LocalDate.of(2026, 1, 5), LocalDate.of(2026, 2, 5)),
                captor.getAllValues().stream().map(Gasto::getData).toList());
        assertEquals(LocalDate.of(2026, 2, 1), fixo.getGeradoAte());
    }

    @Test
    void naoDeveRecriarOQueFoiApagado() {
        fixo(5).setGeradoAte(LocalDate.of(2026, 2, 1));

        servico.garantirGastosDoMesGerados(1L, 2, 2026);

        verify(gastoRepository, never()).save(any());
    }

    @Test
    void devePararNoTotalDeParcelasAoPreencherLacunas() {
        GastoFixo fixo = fixo(5);
        fixo.setTotalParcelas(2);
        fixo.setGeradoAte(LocalDate.of(2025, 11, 1));
        when(gastoRepository.countByGastoFixoId(10L)).thenReturn(0L, 1L, 2L);

        servico.garantirGastosDoMesGerados(1L, 2, 2026);

        verify(gastoRepository, times(2)).save(any());
    }

    @Test
    void naoDeveCobrarOsMesesPausados() {
        GastoFixo fixo = fixo(5);
        fixo.setGeradoAte(LocalDate.of(2025, 10, 1));

        servico.pularMesesPausados(fixo);
        servico.garantirGastosDoMesGerados(1L, 2, 2026);

        assertEquals(LocalDate.of(2026, 2, 5), gastoSalvo().getData());
    }

    private Gasto gastoSalvo() {
        ArgumentCaptor<Gasto> captor = ArgumentCaptor.forClass(Gasto.class);
        verify(gastoRepository).save(captor.capture());
        return captor.getValue();
    }

    private GastoFixo fixo(int diaVencimento) {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        GastoFixo fixo = new GastoFixo();
        fixo.setId(10L);
        fixo.setUsuario(usuario);
        fixo.setCategoria(CategoriaGasto.MORADIA);
        fixo.setValor(new BigDecimal("500.00"));
        fixo.setDescricao("Aluguel");
        fixo.setDiaVencimento(diaVencimento);
        fixo.setDataInicio(LocalDate.of(2025, 1, 1));
        when(gastoFixoRepository.travarAtivosDoUsuario(1L)).thenReturn(List.of(fixo));
        return fixo;
    }
}
