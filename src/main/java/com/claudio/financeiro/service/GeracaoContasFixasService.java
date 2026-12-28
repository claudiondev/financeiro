package com.claudio.financeiro.service;

import com.claudio.financeiro.model.Gasto;
import com.claudio.financeiro.model.GastoFixo;
import com.claudio.financeiro.repository.GastoFixoRepository;
import com.claudio.financeiro.repository.GastoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Cria os lançamentos das contas fixas. Sem rotina agendada (o servidor não roda 24/7): a consulta
 * do mês corrente gera também os meses que ficaram para trás desde a última vez. Cada conta guarda
 * até que mês já gerou, então o que o usuário apagou não volta.
 */
@Service
public class GeracaoContasFixasService {

    private final GastoFixoRepository gastoFixoRepository;
    private final GastoRepository gastoRepository;
    private final Clock relogio;

    public GeracaoContasFixasService(GastoFixoRepository gastoFixoRepository, GastoRepository gastoRepository,
                                     Clock relogio) {
        this.gastoFixoRepository = gastoFixoRepository;
        this.gastoRepository = gastoRepository;
        this.relogio = relogio;
    }

    /** Idempotente: chamar de novo, inclusive ao mesmo tempo, não duplica nada. */
    @Transactional
    public void garantirGastosDoMesGerados(Long usuarioId, int mes, int ano) {
        YearMonth referencia = YearMonth.of(ano, mes);
        if (!referencia.equals(YearMonth.now(relogio))) {
            return;
        }

        // A trava faz requisições simultâneas esperarem: a segunda já enxerga o que a primeira criou
        gastoFixoRepository.travarAtivosDoUsuario(usuarioId).forEach(fixo -> gerarPendentes(fixo, referencia));
    }

    /** Falso quando o mês corrente não é cobrado: antes do início ou financiamento já completo. */
    public boolean cobraNoMesAtual(GastoFixo fixo) {
        return !vencimento(fixo, YearMonth.now(relogio)).isBefore(fixo.getDataInicio())
                && !financiamentoCompleto(fixo);
    }

    /** Faz o mês corrente ser avaliado de novo, depois de uma edição que passou a incluí-lo. */
    public void reabrirMesAtual(GastoFixo fixo) {
        fixo.setGeradoAte(YearMonth.now(relogio).minusMonths(1).atDay(1));
    }

    /** Usado ao reativar: os meses em que a conta esteve pausada não viram atraso. */
    public void pularMesesPausados(GastoFixo fixo) {
        LocalDate mesAnterior = YearMonth.now(relogio).minusMonths(1).atDay(1);
        if (fixo.getGeradoAte() != null && fixo.getGeradoAte().isBefore(mesAnterior)) {
            fixo.setGeradoAte(mesAnterior);
        }
    }

    private void gerarPendentes(GastoFixo fixo, YearMonth atual) {
        // Conta sem histórico começa no mês corrente: nada retroativo
        YearMonth mes = fixo.getGeradoAte() == null ? atual : YearMonth.from(fixo.getGeradoAte()).plusMonths(1);
        for (; !mes.isAfter(atual); mes = mes.plusMonths(1)) {
            gerarSeNecessario(fixo, mes);
        }
        fixo.setGeradoAte(atual.atDay(1));
    }

    private void gerarSeNecessario(GastoFixo fixo, YearMonth mes) {
        LocalDate vencimento = vencimento(fixo, mes);
        if (vencimento.isBefore(fixo.getDataInicio()) || financiamentoCompleto(fixo)) {
            return;
        }
        if (gastoRepository.existsByGastoFixoIdAndDataBetween(fixo.getId(), mes.atDay(1), mes.atEndOfMonth())) {
            return;
        }
        gastoRepository.save(criarPendente(fixo, vencimento));
    }

    private LocalDate vencimento(GastoFixo fixo, YearMonth mes) {
        return mes.atDay(Math.min(fixo.getDiaVencimento(), mes.lengthOfMonth()));
    }

    private boolean financiamentoCompleto(GastoFixo fixo) {
        return fixo.getTotalParcelas() != null
                && gastoRepository.countByGastoFixoId(fixo.getId()) >= fixo.getTotalParcelas();
    }

    private Gasto criarPendente(GastoFixo fixo, LocalDate vencimento) {
        Gasto gasto = new Gasto();
        gasto.setDescricao(fixo.getDescricao());
        gasto.setValor(fixo.getValor());
        gasto.setCategoria(fixo.getCategoria());
        gasto.setUsuario(fixo.getUsuario());
        gasto.setGastoFixo(fixo);
        gasto.setPago(false);
        gasto.setData(vencimento);
        return gasto;
    }
}
