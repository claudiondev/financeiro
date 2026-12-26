package com.claudio.financeiro.dto;

import com.claudio.financeiro.model.CategoriaGasto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Lançamento de conta fixa não pago em um mês anterior ao atual. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContaAtrasadaDTO {

    private Long gastoId;
    private Long gastoFixoId;
    private String descricao;
    private CategoriaGasto categoria;
    private BigDecimal valor;
    private LocalDate dataVencimento;
}
