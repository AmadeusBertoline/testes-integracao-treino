package com.testes_integracao.testes_integracao.produto;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProdutoControllerIntegracaoTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProdutoRepository repository;

    @BeforeEach
    void limparBanco() {
        repository.deleteAll();
    }

    @Test
    void deveCriarProdutoESalvarNoBanco() throws Exception {
        // ARRANGE (preparar)
        String json = """
                {
                  "nome": "Notebook",
                  "preco": 3500.00,
                  "quantidade": 10
                }
                """;

        // ACT + ASSERT da resposta HTTP
        mockMvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Notebook"))
                .andExpect(jsonPath("$.quantidade").value(10));

        // ASSERT do banco de dados
        List<Produto> produtosNoBanco = repository.findAll();
        assertThat(produtosNoBanco).hasSize(1);

        Produto salvo = produtosNoBanco.get(0);
        assertThat(salvo.getNome()).isEqualTo("Notebook");
        assertThat(salvo.getPreco()).isEqualByComparingTo(new BigDecimal("3500.00"));
        assertThat(salvo.getQuantidade()).isEqualTo(10);
    }
}
