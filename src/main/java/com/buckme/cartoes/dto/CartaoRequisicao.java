package com.buckme.cartoes.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * DTO de entrada para criação e atualização de cartão.
 */
public record CartaoRequisicao(
        @NotBlank(message = "O nome do cartão é obrigatório.")
        @Size(max = 100, message = "O nome do cartão deve ter no máximo 100 caracteres.")
        String nome,

        @NotNull(message = "O limite do cartão é obrigatório.")
        @Positive(message = "O limite do cartão deve ser maior que zero.")
        BigDecimal limite,

        @Min(value = 1, message = "O dia de fechamento deve estar entre 1 e 31.")
        @Max(value = 31, message = "O dia de fechamento deve estar entre 1 e 31.")
        Integer diaFechamento,

        @Min(value = 1, message = "O dia de vencimento deve estar entre 1 e 31.")
        @Max(value = 31, message = "O dia de vencimento deve estar entre 1 e 31.")
        Integer diaVencimento,

        Boolean ativo
) {
}
