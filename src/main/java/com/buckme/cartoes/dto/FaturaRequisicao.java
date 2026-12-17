package com.buckme.cartoes.dto;

import com.buckme.cartoes.model.StatusFatura;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * DTO de entrada para criação e atualização de fatura.
 */
public record FaturaRequisicao(
        @NotNull(message = "A competência da fatura é obrigatória.")
        YearMonth competencia,

        @NotNull(message = "O valor da fatura é obrigatório.")
        @PositiveOrZero(message = "O valor da fatura não pode ser negativo.")
        BigDecimal valor,

        @NotNull(message = "A data de vencimento da fatura é obrigatória.")
        LocalDate dataVencimento,

        StatusFatura status
) {
}
