package com.buckme.cartoes.dto;

import com.buckme.cartoes.model.Fatura;
import com.buckme.cartoes.model.StatusFatura;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * DTO de resposta com os dados de uma fatura.
 */
public record FaturaResposta(
        Long id,
        Long cartaoId,
        String nomeCartao,
        YearMonth competencia,
        BigDecimal valor,
        LocalDate dataVencimento,
        StatusFatura status,
        Instant criadoEm,
        Instant atualizadoEm
) {

    public static FaturaResposta de(Fatura fatura) {
        return new FaturaResposta(
                fatura.getId(),
                fatura.getCartao().getId(),
                fatura.getCartao().getNome(),
                fatura.getCompetencia(),
                fatura.getValor(),
                fatura.getDataVencimento(),
                fatura.getStatus(),
                fatura.getCriadoEm(),
                fatura.getAtualizadoEm()
        );
    }
}
