package com.buckme.cartoes.service;

import com.buckme.cartoes.dto.CartaoRequisicao;
import com.buckme.cartoes.dto.CartaoResposta;
import com.buckme.cartoes.model.Cartao;
import com.buckme.cartoes.repository.CartaoRepository;
import com.buckme.cartoes.repository.FaturaRepository;
import com.buckme.common.exception.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Serviço responsável pelas regras de negócio e gerenciamento de cartões.
 */
@Service
public class CartaoService {

    private final CartaoRepository cartaoRepository;
    private final FaturaRepository faturaRepository;

    public CartaoService(CartaoRepository cartaoRepository, FaturaRepository faturaRepository) {
        this.cartaoRepository = cartaoRepository;
        this.faturaRepository = faturaRepository;
    }

    @Transactional
    public CartaoResposta criar(CartaoRequisicao requisicao) {
        boolean ativo = requisicao.ativo() == null || requisicao.ativo();
        Cartao cartao = new Cartao(
                requisicao.nome().trim(),
                requisicao.limite(),
                requisicao.diaFechamento(),
                requisicao.diaVencimento(),
                ativo
        );
        Cartao salvo = cartaoRepository.save(cartao);
        return converterParaResposta(salvo);
    }

    @Transactional(readOnly = true)
    public List<CartaoResposta> listar(Boolean ativo) {
        List<Cartao> cartoes = ativo != null
                ? cartaoRepository.findAllByAtivoOrderByNomeAsc(ativo)
                : cartaoRepository.findAllByOrderByNomeAsc();
        return cartoes.stream()
                .map(this::converterParaResposta)
                .toList();
    }

    @Transactional(readOnly = true)
    public CartaoResposta buscarPorId(Long id) {
        Cartao cartao = buscarEntidadePorId(id);
        return converterParaResposta(cartao);
    }

    @Transactional
    public CartaoResposta atualizar(Long id, CartaoRequisicao requisicao) {
        Cartao cartao = buscarEntidadePorId(id);
        cartao.atualizar(
                requisicao.nome().trim(),
                requisicao.limite(),
                requisicao.diaFechamento(),
                requisicao.diaVencimento(),
                requisicao.ativo()
        );
        Cartao atualizado = cartaoRepository.saveAndFlush(cartao);
        return converterParaResposta(atualizado);
    }

    @Transactional
    public void inativar(Long id) {
        Cartao cartao = buscarEntidadePorId(id);
        cartao.inativar();
        cartaoRepository.save(cartao);
    }

    /**
     * Busca a entidade Cartao para uso interno na feature de cartões.
     */
    @Transactional(readOnly = true)
    public Cartao buscarEntidadePorId(Long id) {
        return cartaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cartão não encontrado para o id: " + id));
    }

    private CartaoResposta converterParaResposta(Cartao cartao) {
        BigDecimal limiteUtilizado = calcularLimiteUtilizado(cartao);
        return CartaoResposta.de(cartao, limiteUtilizado);
    }

    private BigDecimal calcularLimiteUtilizado(Cartao cartao) {
        BigDecimal somaEmAberto = faturaRepository.somarValorEmAbertoPorCartao(cartao.getId());
        return somaEmAberto != null
                ? somaEmAberto.setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }
}
