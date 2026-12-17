package com.buckme.cartoes.dto;

import com.buckme.cartoes.model.Cartao;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * DTO de resposta com dados do cartão e resumo de limite.
 */
public record CartaoResposta(
        Long id,
        String nome,
        BigDecimal limite,
        BigDecimal limiteUtilizado,
        BigDecimal limiteDisponivel,
        Integer diaFechamento,
        Integer diaVencimento,
        boolean ativo,
        Instant criadoEm,
        Instant atualizadoEm
) {

    public static CartaoResposta de(Cartao cartao, BigDecimal limiteUtilizado) {
        return new CartaoResposta(
                cartao.getId(),
                cartao.getNome(),
                cartao.getLimite(),
                limiteUtilizado,
                cartao.calcularLimiteDisponivel(limiteUtilizado),
                cartao.getDiaFechamento(),
                cartao.getDiaVencimento(),
                cartao.isAtivo(),
                cartao.getCriadoEm(),
                cartao.getAtualizadoEm()
        );
    }
}
