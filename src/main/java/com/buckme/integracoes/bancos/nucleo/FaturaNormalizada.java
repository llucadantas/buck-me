package com.buckme.integracoes.bancos.nucleo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * Representação normalizada de uma fatura de cartão de crédito retornada por uma integração bancária.
 */
public record FaturaNormalizada(
        String idCartaoExterno,
        String nomeExibicaoCartao,
        YearMonth competencia,
        LocalDate dataFechamento,
        LocalDate dataVencimento,
        BigDecimal valorTotal,
        List<ItemFaturaNormalizado> itens
) {
    public record ItemFaturaNormalizado(
            String idExterno,
            String descricao,
            BigDecimal valor,
            LocalDate dataCompra,
            Integer numeroParcela,
            Integer totalParcelas
    ) {
    }
}
