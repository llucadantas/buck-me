package com.buckme.cartoes.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Objects;

/**
 * Entidade que representa uma fatura mensal de um cartão de crédito.
 */
@Entity
@Table(name = "faturas")
public class Fatura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cartao_id", nullable = false)
    private Cartao cartao;

    @Column(nullable = false, length = 7)
    private YearMonth competencia;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal valor;

    @Column(name = "data_vencimento", nullable = false)
    private LocalDate dataVencimento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusFatura status;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    protected Fatura() {
    }

    public Fatura(
            Cartao cartao,
            YearMonth competencia,
            BigDecimal valor,
            LocalDate dataVencimento,
            StatusFatura status
    ) {
        this.cartao = Objects.requireNonNull(cartao, "O cartão da fatura não pode ser nulo.");
        this.competencia = Objects.requireNonNull(competencia, "A competência da fatura não pode ser nula.");
        this.valor = normalizarValor(valor);
        this.dataVencimento = Objects.requireNonNull(dataVencimento, "A data de vencimento não pode ser nula.");
        this.status = status != null ? status : StatusFatura.ABERTA;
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
     * Atualiza os dados editáveis da fatura.
     */
    public void atualizar(
            YearMonth competencia,
            BigDecimal valor,
            LocalDate dataVencimento,
            StatusFatura status
    ) {
        this.competencia = Objects.requireNonNull(competencia, "A competência da fatura não pode ser nula.");
        this.valor = normalizarValor(valor);
        this.dataVencimento = Objects.requireNonNull(dataVencimento, "A data de vencimento não pode ser nula.");
        if (status != null) {
            this.status = status;
        }
    }

    /**
     * Marca a fatura como paga.
     */
    public void marcarComoPaga() {
        this.status = StatusFatura.PAGA;
    }

    private BigDecimal normalizarValor(BigDecimal valorInformado) {
        return Objects.requireNonNull(valorInformado, "O valor da fatura não pode ser nulo.")
                .setScale(2, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public Cartao getCartao() {
        return cartao;
    }

    public YearMonth getCompetencia() {
        return competencia;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public LocalDate getDataVencimento() {
        return dataVencimento;
    }

    public StatusFatura getStatus() {
        return status;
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
        if (!(o instanceof Fatura outra)) {
            return false;
        }
        return id != null && Objects.equals(id, outra.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
