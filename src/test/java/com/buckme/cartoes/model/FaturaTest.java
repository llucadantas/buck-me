package com.buckme.cartoes.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.assertj.core.api.Assertions.assertThat;

class FaturaTest {

    @Test
    void deveCriarFaturaComStatusAbertaPorPadraoEEscalaFinanceira() {
        Cartao cartao = new Cartao("Nubank", new BigDecimal("5000.00"), 5, 12, true);
        Fatura fatura = new Fatura(
                cartao,
                YearMonth.of(2026, 12),
                new BigDecimal("1250.555"),
                LocalDate.of(2026, 12, 12),
                null
        );

        assertThat(fatura.getStatus()).isEqualTo(StatusFatura.ABERTA);
        assertThat(fatura.getValor()).isEqualByComparingTo("1250.56");
        assertThat(fatura.getValor().scale()).isEqualTo(2);
    }

    @Test
    void deveAtualizarEMarcarFaturaComoPaga() {
        Cartao cartao = new Cartao("Inter", new BigDecimal("3000.00"), 10, 17, true);
        Fatura fatura = new Fatura(
                cartao,
                YearMonth.of(2026, 11),
                new BigDecimal("800.00"),
                LocalDate.of(2026, 11, 17),
                StatusFatura.ABERTA
        );

        fatura.atualizar(
                YearMonth.of(2026, 12),
                new BigDecimal("950.25"),
                LocalDate.of(2026, 12, 17),
                StatusFatura.FECHADA
        );
        assertThat(fatura.getCompetencia()).isEqualTo(YearMonth.of(2026, 12));
        assertThat(fatura.getValor()).isEqualByComparingTo("950.25");
        assertThat(fatura.getStatus()).isEqualTo(StatusFatura.FECHADA);

        fatura.marcarComoPaga();
        assertThat(fatura.getStatus()).isEqualTo(StatusFatura.PAGA);
    }
}
