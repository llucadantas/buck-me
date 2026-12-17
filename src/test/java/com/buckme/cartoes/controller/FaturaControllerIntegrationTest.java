package com.buckme.cartoes.controller;

import com.buckme.cartoes.model.Cartao;
import com.buckme.cartoes.repository.CartaoRepository;
import com.buckme.cartoes.repository.FaturaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class FaturaControllerIntegrationTest {

    @Autowired
    private WebApplicationContext contextoWeb;

    @Autowired
    private CartaoRepository cartaoRepository;

    @Autowired
    private FaturaRepository faturaRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;
    private Long cartaoId;

    @BeforeEach
    void configurar() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(contextoWeb).build();
        faturaRepository.deleteAll();
        cartaoRepository.deleteAll();

        Cartao cartao = cartaoRepository.save(
                new Cartao("Nubank", new BigDecimal("5000.00"), 5, 12, true)
        );
        this.cartaoId = cartao.getId();
    }

    @Test
    void deveGerenciarFaturasEAtualizarLimiteDisponivelDoCartao() throws Exception {
        String payloadFatura1 = """
                {
                  "competencia": "2026-12",
                  "valor": 1200.00,
                  "dataVencimento": "2026-12-12"
                }
                """;

        MvcResult res1 = mockMvc.perform(post("/api/cartoes/{cartaoId}/faturas", cartaoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadFatura1))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.cartaoId").value(cartaoId))
                .andExpect(jsonPath("$.nomeCartao").value("Nubank"))
                .andExpect(jsonPath("$.competencia").value("2026-12"))
                .andExpect(jsonPath("$.valor").value(1200.00))
                .andExpect(jsonPath("$.status").value("ABERTA"))
                .andReturn();

        JsonNode json1 = objectMapper.readTree(res1.getResponse().getContentAsString());
        long fatura1Id = json1.get("id").asLong();

        String payloadFatura2 = """
                {
                  "competencia": "2027-01",
                  "valor": 800.00,
                  "dataVencimento": "2027-01-12",
                  "status": "FECHADA"
                }
                """;

        MvcResult res2 = mockMvc.perform(post("/api/cartoes/{cartaoId}/faturas", cartaoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadFatura2))
                .andExpect(status().isCreated())
                .andReturn();

        long fatura2Id = objectMapper.readTree(res2.getResponse().getContentAsString()).get("id").asLong();

        // Verifica limite utilizado (1200 + 800 = 2000) e disponível (3000)
        mockMvc.perform(get("/api/cartoes/{id}", cartaoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.limiteUtilizado").value(2000.00))
                .andExpect(jsonPath("$.limiteDisponivel").value(3000.00));

        // Lista unificada com totalizador
        mockMvc.perform(get("/api/faturas")
                        .param("cartaoId", cartaoId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.faturas.length()").value(2))
                .andExpect(jsonPath("$.totalGeral").value(2000.00));

        // Filtro por competência
        mockMvc.perform(get("/api/faturas")
                        .param("competencia", "2026-12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.faturas.length()").value(1))
                .andExpect(jsonPath("$.totalGeral").value(1200.00));

        // Atualiza fatura 1
        String payloadAtualizacao = """
                {
                  "competencia": "2026-12",
                  "valor": 1500.00,
                  "dataVencimento": "2026-12-15",
                  "status": "FECHADA"
                }
                """;
        mockMvc.perform(put("/api/faturas/{id}", fatura1Id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadAtualizacao))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valor").value(1500.00))
                .andExpect(jsonPath("$.status").value("FECHADA"));

        // Paga fatura 1 e verifica liberação do limite do cartão
        mockMvc.perform(patch("/api/faturas/{id}/pagar", fatura1Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAGA"));

        mockMvc.perform(get("/api/cartoes/{id}", cartaoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.limiteUtilizado").value(800.00))
                .andExpect(jsonPath("$.limiteDisponivel").value(4200.00));

        // Exclui fatura 2
        mockMvc.perform(delete("/api/faturas/{id}", fatura2Id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/faturas/{id}", fatura2Id))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveRetornarErroQuandoCartaoOuFaturaNaoExistir() throws Exception {
        String payload = """
                {
                  "competencia": "2026-12",
                  "valor": 500.00,
                  "dataVencimento": "2026-12-12"
                }
                """;

        mockMvc.perform(post("/api/cartoes/99999/faturas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso Não Encontrado"));

        mockMvc.perform(patch("/api/faturas/99999/pagar"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso Não Encontrado"));
    }
}
