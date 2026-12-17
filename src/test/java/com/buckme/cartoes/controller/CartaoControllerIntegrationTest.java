package com.buckme.cartoes.controller;

import com.buckme.cartoes.repository.CartaoRepository;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class CartaoControllerIntegrationTest {

    @Autowired
    private WebApplicationContext contextoWeb;

    @Autowired
    private CartaoRepository cartaoRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(contextoWeb).build();
        cartaoRepository.deleteAll();
    }

    @Test
    void deveExecutarCicloCompletoDeCrudDeCartao() throws Exception {
        String payloadCriacao = """
                {
                  "nome": "Nubank Ultravioleta",
                  "limite": 10000.00,
                  "diaFechamento": 5,
                  "diaVencimento": 12
                }
                """;

        MvcResult resultadoCriacao = mockMvc.perform(post("/api/cartoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadCriacao))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.nome").value("Nubank Ultravioleta"))
                .andExpect(jsonPath("$.limite").value(10000.00))
                .andExpect(jsonPath("$.limiteUtilizado").value(0.00))
                .andExpect(jsonPath("$.limiteDisponivel").value(10000.00))
                .andExpect(jsonPath("$.ativo").value(true))
                .andReturn();

        JsonNode jsonCriado = objectMapper.readTree(resultadoCriacao.getResponse().getContentAsString());
        long id = jsonCriado.get("id").asLong();

        mockMvc.perform(get("/api/cartoes/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.nome").value("Nubank Ultravioleta"));

        String payloadAtualizacao = """
                {
                  "nome": "Nubank Principal",
                  "limite": 15000.00,
                  "diaFechamento": 7,
                  "diaVencimento": 15,
                  "ativo": true
                }
                """;

        mockMvc.perform(put("/api/cartoes/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadAtualizacao))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Nubank Principal"))
                .andExpect(jsonPath("$.limite").value(15000.00))
                .andExpect(jsonPath("$.limiteDisponivel").value(15000.00))
                .andExpect(jsonPath("$.diaFechamento").value(7))
                .andExpect(jsonPath("$.diaVencimento").value(15));

        mockMvc.perform(get("/api/cartoes").param("ativo", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(id));

        mockMvc.perform(delete("/api/cartoes/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/cartoes").param("ativo", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(get("/api/cartoes/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ativo").value(false));

        assertThat(cartaoRepository.findById(id)).isPresent();
    }

    @Test
    void deveRetornarErroDeValidacaoAoCriarCartaoInvalido() throws Exception {
        String payloadInvalido = """
                {
                  "nome": " ",
                  "limite": -100,
                  "diaFechamento": 35
                }
                """;

        mockMvc.perform(post("/api/cartoes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Erro de Validação"))
                .andExpect(jsonPath("$.erros.nome").exists())
                .andExpect(jsonPath("$.erros.limite").exists())
                .andExpect(jsonPath("$.erros.diaFechamento").exists());
    }

    @Test
    void deveRetornar404QuandoCartaoNaoExistir() throws Exception {
        mockMvc.perform(get("/api/cartoes/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Recurso Não Encontrado"));
    }
}
