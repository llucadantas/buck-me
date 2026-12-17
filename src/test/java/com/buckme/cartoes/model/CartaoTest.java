package com.buckme.cartoes.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class CartaoTest {

    @Test
    void deveCalcularLimiteDisponivelComEscalaFinanceira() {
        Cartao cartao = new Cartao("Nubank", new BigDecimal("5000.00"), 5, 12, true);

        BigDecimal disponivel = cartao.calcularLimiteDisponivel(new BigDecimal("1234.567"));

        assertThat(disponivel).isEqualByComparingTo("3765.43");
        assertThat(disponivel.scale()).isEqualTo(2);
    }

    @Test
    void deveConsiderarZeroQuandoLimiteUtilizadoForNulo() {
        Cartao cartao = new Cartao("Inter", new BigDecimal("3000"), null, null, true);

        BigDecimal disponivel = cartao.calcularLimiteDisponivel(null);

        assertThat(disponivel).isEqualByComparingTo("3000.00");
        assertThat(disponivel.scale()).isEqualTo(2);
    }

    @Test
    void deveAtualizarEInativarCartao() {
        Cartao cartao = new Cartao("Itau", new BigDecimal("2500.00"), 10, 17, true);

        cartao.atualizar("Itau Black", new BigDecimal("8000.50"), 12, 20, true);
        assertThat(cartao.getNome()).isEqualTo("Itau Black");
        assertThat(cartao.getLimite()).isEqualByComparingTo("8000.50");
        assertThat(cartao.getDiaFechamento()).isEqualTo(12);
        assertThat(cartao.getDiaVencimento()).isEqualTo(20);
        assertThat(cartao.isAtivo()).isTrue();

        cartao.inativar();
        assertThat(cartao.isAtivo()).isFalse();
    }
}
