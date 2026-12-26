package com.claudio.financeiro.service;

import com.claudio.financeiro.dto.ContaAtrasadaDTO;
import com.claudio.financeiro.model.Gasto;
import com.claudio.financeiro.repository.GastoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Pendências de meses anteriores. Só lê o que já foi gerado: o mês corrente continua no status
 * de cada conta fixa (GastoFixoService).
 */
@Service
public class ContasAtrasadasService {

    private final GastoRepository gastoRepository;
    private final Clock relogio;

    public ContasAtrasadasService(GastoRepository gastoRepository, Clock relogio) {
        this.gastoRepository = gastoRepository;
        this.relogio = relogio;
    }

    @Transactional(readOnly = true)
    public List<ContaAtrasadaDTO> listar(Long usuarioId) {
        LocalDate inicioDoMes = LocalDate.now(relogio).withDayOfMonth(1);

        return gastoRepository.findByUsuarioIdAndPagoFalseAndDataBeforeOrderByDataAsc(usuarioId, inicioDoMes)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    private ContaAtrasadaDTO toDTO(Gasto gasto) {
        Long gastoFixoId = gasto.getGastoFixo() != null ? gasto.getGastoFixo().getId() : null;
        return new ContaAtrasadaDTO(gasto.getId(), gastoFixoId, gasto.getDescricao(),
                gasto.getCategoria(), gasto.getValor(), gasto.getData());
    }
}
