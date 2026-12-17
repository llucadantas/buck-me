package com.buckme.cartoes.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO de resposta para listagem unificada de faturas com totalizador geral do período.
 */
public record FaturasResumoResposta(
        List<FaturaResposta> faturas,
        BigDecimal totalGeral
) {
}
