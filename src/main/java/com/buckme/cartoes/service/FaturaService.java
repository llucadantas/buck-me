package com.buckme.cartoes.service;

import com.buckme.cartoes.dto.FaturaRequisicao;
import com.buckme.cartoes.dto.FaturaResposta;
import com.buckme.cartoes.dto.FaturasResumoResposta;
import com.buckme.cartoes.model.Cartao;
import com.buckme.cartoes.model.Fatura;
import com.buckme.cartoes.model.StatusFatura;
import com.buckme.cartoes.repository.FaturaRepository;
import com.buckme.common.exception.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.List;

/**
 * Serviço responsável pelas regras de negócio e gerenciamento de faturas de cartões.
 */
@Service
public class FaturaService {

    private final FaturaRepository faturaRepository;
    private final CartaoService cartaoService;

    public FaturaService(FaturaRepository faturaRepository, CartaoService cartaoService) {
        this.faturaRepository = faturaRepository;
        this.cartaoService = cartaoService;
    }

    @Transactional
    public FaturaResposta criar(Long cartaoId, FaturaRequisicao requisicao) {
        Cartao cartao = cartaoService.buscarEntidadePorId(cartaoId);
        Fatura fatura = new Fatura(
                cartao,
                requisicao.competencia(),
                requisicao.valor(),
                requisicao.dataVencimento(),
                requisicao.status()
        );
        Fatura salva = faturaRepository.save(fatura);
        return FaturaResposta.de(salva);
    }

    @Transactional(readOnly = true)
    public FaturasResumoResposta listar(YearMonth competencia, StatusFatura status, Long cartaoId) {
        List<FaturaResposta> faturas = faturaRepository.buscarComFiltros(competencia, status, cartaoId).stream()
                .map(FaturaResposta::de)
                .toList();

        BigDecimal totalGeral = faturas.stream()
                .map(FaturaResposta::valor)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        return new FaturasResumoResposta(faturas, totalGeral);
    }

    @Transactional(readOnly = true)
    public FaturaResposta buscarPorId(Long id) {
        Fatura fatura = buscarEntidadePorId(id);
        return FaturaResposta.de(fatura);
    }

    @Transactional
    public FaturaResposta atualizar(Long id, FaturaRequisicao requisicao) {
        Fatura fatura = buscarEntidadePorId(id);
        fatura.atualizar(
                requisicao.competencia(),
                requisicao.valor(),
                requisicao.dataVencimento(),
                requisicao.status()
        );
        Fatura atualizada = faturaRepository.saveAndFlush(fatura);
        return FaturaResposta.de(atualizada);
    }

    @Transactional
    public FaturaResposta marcarComoPaga(Long id) {
        Fatura fatura = buscarEntidadePorId(id);
        fatura.marcarComoPaga();
        Fatura paga = faturaRepository.saveAndFlush(fatura);
        return FaturaResposta.de(paga);
    }

    @Transactional
    public void excluir(Long id) {
        Fatura fatura = buscarEntidadePorId(id);
        faturaRepository.delete(fatura);
    }

    private Fatura buscarEntidadePorId(Long id) {
        return faturaRepository.buscarPorIdComCartao(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fatura não encontrada para o id: " + id));
    }
}
