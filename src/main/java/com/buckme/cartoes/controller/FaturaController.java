package com.buckme.cartoes.controller;

import com.buckme.cartoes.dto.FaturaRequisicao;
import com.buckme.cartoes.dto.FaturaResposta;
import com.buckme.cartoes.dto.FaturasResumoResposta;
import com.buckme.cartoes.model.StatusFatura;
import com.buckme.cartoes.service.FaturaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.YearMonth;

/**
 * Controlador REST para gerenciamento de faturas de cartões.
 */
@RestController
@RequestMapping("/api")
public class FaturaController {

    private final FaturaService faturaService;

    public FaturaController(FaturaService faturaService) {
        this.faturaService = faturaService;
    }

    @PostMapping("/cartoes/{cartaoId}/faturas")
    public ResponseEntity<FaturaResposta> criar(
            @PathVariable Long cartaoId,
            @Valid @RequestBody FaturaRequisicao requisicao
    ) {
        FaturaResposta resposta = faturaService.criar(cartaoId, requisicao);
        URI localizacao = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/api/faturas/{id}")
                .buildAndExpand(resposta.id())
                .toUri();
        return ResponseEntity.created(localizacao).body(resposta);
    }

    @GetMapping("/faturas")
    public ResponseEntity<FaturasResumoResposta> listar(
            @RequestParam(required = false) YearMonth competencia,
            @RequestParam(required = false) StatusFatura status,
            @RequestParam(required = false) Long cartaoId
    ) {
        return ResponseEntity.ok(faturaService.listar(competencia, status, cartaoId));
    }

    @GetMapping("/faturas/{id}")
    public ResponseEntity<FaturaResposta> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(faturaService.buscarPorId(id));
    }

    @PutMapping("/faturas/{id}")
    public ResponseEntity<FaturaResposta> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody FaturaRequisicao requisicao
    ) {
        return ResponseEntity.ok(faturaService.atualizar(id, requisicao));
    }

    @PatchMapping("/faturas/{id}/pagar")
    public ResponseEntity<FaturaResposta> marcarComoPaga(@PathVariable Long id) {
        return ResponseEntity.ok(faturaService.marcarComoPaga(id));
    }

    @DeleteMapping("/faturas/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        faturaService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
