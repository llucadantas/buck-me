package com.buckme.integracoes.bancos.nucleo;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/**
 * Contrato comum que toda integração bancária em {@code integracoes/bancos/<banco>} deve implementar.
 */
public interface ProvedorBancario {

    /**
     * Identificador único e estável da instituição (ex: "nubank", "inter", "itau").
     */
    String idProvedor();

    /**
     * Busca transações financeiras normalizadas em um intervalo de datas.
     */
    List<TransacaoNormalizada> buscarTransacoes(LocalDate dataInicio, LocalDate dataFim);

    /**
     * Busca faturas de cartão de crédito normalizadas para uma competência.
     */
    List<FaturaNormalizada> buscarFaturas(YearMonth competencia);
}
