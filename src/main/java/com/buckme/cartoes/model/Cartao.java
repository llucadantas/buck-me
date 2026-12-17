package com.buckme.cartoes.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Objects;

/**
 * Entidade que representa um cartão de crédito cadastrado manualmente no sistema.
 */
@Entity
@Table(name = "cartoes")
public class Cartao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal limite;

    @Column(name = "dia_fechamento")
    private Integer diaFechamento;

    @Column(name = "dia_vencimento")
    private Integer diaVencimento;

    @Column(nullable = false)
    private boolean ativo = true;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    protected Cartao() {
    }

    public Cartao(String nome, BigDecimal limite, Integer diaFechamento, Integer diaVencimento, boolean ativo) {
        this.nome = nome;
        this.limite = normalizarValor(limite);
        this.diaFechamento = diaFechamento;
        this.diaVencimento = diaVencimento;
        this.ativo = ativo;
    }

    @PrePersist
    protected void aoCriar() {
        Instant agora = Instant.now();
        this.criadoEm = agora;
        this.atualizadoEm = agora;
    }

    @PreUpdate
    protected void aoAtualizar() {
        this.atualizadoEm = Instant.now();
    }

    /**
     * Atualiza os dados editáveis do cartão.
     */
    public void atualizar(String nome, BigDecimal limite, Integer diaFechamento, Integer diaVencimento, Boolean ativo) {
        this.nome = nome;
        this.limite = normalizarValor(limite);
        this.diaFechamento = diaFechamento;
        this.diaVencimento = diaVencimento;
        if (ativo != null) {
            this.ativo = ativo;
        }
    }

    /**
     * Inativa o cartão sem remover seu histórico.
     */
    public void inativar() {
        this.ativo = false;
    }

    /**
     * Calcula o limite disponível subtraindo o valor das faturas em aberto do limite total.
     */
    public BigDecimal calcularLimiteDisponivel(BigDecimal limiteUtilizado) {
        BigDecimal utilizado = limiteUtilizado != null ? normalizarValor(limiteUtilizado) : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        return this.limite.subtract(utilizado).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal normalizarValor(BigDecimal valor) {
        return Objects.requireNonNull(valor, "O limite do cartão não pode ser nulo.")
                .setScale(2, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getLimite() {
        return limite;
    }

    public Integer getDiaFechamento() {
        return diaFechamento;
    }

    public Integer getDiaVencimento() {
        return diaVencimento;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public Instant getAtualizadoEm() {
        return atualizadoEm;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Cartao outro)) {
            return false;
        }
        return id != null && Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
