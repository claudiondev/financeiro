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
 * Cria os lançamentos das contas fixas. Sem rotina agendada (o servidor não roda 24/7): as
 * consultas chamam este serviço, que só gera o mês corrente. Gerar um mês passado criaria
 * atraso de conta talvez já paga, e um mês futuro consumiria parcelas antes da hora.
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
        gastoFixoRepository.travarAtivosDoUsuario(usuarioId).forEach(fixo -> gerarSeNecessario(fixo, referencia));
    }

    private void gerarSeNecessario(GastoFixo fixo, YearMonth referencia) {
        LocalDate vencimento = referencia.atDay(Math.min(fixo.getDiaVencimento(), referencia.lengthOfMonth()));
        if (vencimento.isBefore(fixo.getDataInicio()) || financiamentoCompleto(fixo)) {
            return;
        }
        if (gastoRepository.existsByGastoFixoIdAndDataBetween(fixo.getId(), referencia.atDay(1), referencia.atEndOfMonth())) {
            return;
        }
        gastoRepository.save(criarPendente(fixo, vencimento));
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
