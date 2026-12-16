package com.buckme.integracoes.bancos.nucleo;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Representação normalizada de uma transação bancária independente do banco de origem.
 */
public record TransacaoNormalizada(
        String idExterno,
        String descricao,
        BigDecimal valor,
        LocalDate data,
        TipoTransacao tipo
) {
    public enum TipoTransacao {
        RECEITA,
        DESPESA
    }
}
