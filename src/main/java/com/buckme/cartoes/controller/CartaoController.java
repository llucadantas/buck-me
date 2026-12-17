package com.buckme.cartoes.controller;

import com.buckme.cartoes.dto.CartaoRequisicao;
import com.buckme.cartoes.dto.CartaoResposta;
import com.buckme.cartoes.service.CartaoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Controlador REST para gerenciamento de cartões.
 */
@RestController
@RequestMapping("/api/cartoes")
public class CartaoController {

    private final CartaoService cartaoService;

    public CartaoController(CartaoService cartaoService) {
        this.cartaoService = cartaoService;
    }

    @PostMapping
    public ResponseEntity<CartaoResposta> criar(@Valid @RequestBody CartaoRequisicao requisicao) {
        CartaoResposta resposta = cartaoService.criar(requisicao);
        URI localizacao = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(resposta.id())
                .toUri();
        return ResponseEntity.created(localizacao).body(resposta);
    }

    @GetMapping
    public ResponseEntity<List<CartaoResposta>> listar(@RequestParam(required = false) Boolean ativo) {
        return ResponseEntity.ok(cartaoService.listar(ativo));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CartaoResposta> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(cartaoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CartaoResposta> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody CartaoRequisicao requisicao
    ) {
        return ResponseEntity.ok(cartaoService.atualizar(id, requisicao));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> inativar(@PathVariable Long id) {
        cartaoService.inativar(id);
        return ResponseEntity.noContent().build();
    }
}
