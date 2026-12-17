package com.buckme.cartoes.repository;

import com.buckme.cartoes.model.Fatura;
import com.buckme.cartoes.model.StatusFatura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

/**
 * Repositório JPA para persistência e consulta de faturas de cartões.
 */
public interface FaturaRepository extends JpaRepository<Fatura, Long> {

    @Query("""
            SELECT f FROM Fatura f
            JOIN FETCH f.cartao c
            WHERE f.id = :id
            """)
    Optional<Fatura> buscarPorIdComCartao(@Param("id") Long id);

    @Query("""
            SELECT f FROM Fatura f
            JOIN FETCH f.cartao c
            WHERE (:competencia IS NULL OR f.competencia = :competencia)
              AND (:status IS NULL OR f.status = :status)
              AND (:cartaoId IS NULL OR c.id = :cartaoId)
            ORDER BY f.dataVencimento ASC, f.id ASC
            """)
    List<Fatura> buscarComFiltros(
            @Param("competencia") YearMonth competencia,
            @Param("status") StatusFatura status,
            @Param("cartaoId") Long cartaoId
    );

    /**
     * Soma os valores das faturas ainda não pagas (ABERTA e FECHADA) de um cartão.
     */
    @Query("""
            SELECT COALESCE(SUM(f.valor), 0)
            FROM Fatura f
            WHERE f.cartao.id = :cartaoId
              AND f.status <> com.buckme.cartoes.model.StatusFatura.PAGA
            """)
    BigDecimal somarValorEmAbertoPorCartao(@Param("cartaoId") Long cartaoId);
}
