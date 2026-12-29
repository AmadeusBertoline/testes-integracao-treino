package com.testes_integracao.testes_integracao.produto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class ProdutoControllerIntegracaoTest {

        private MockMvc mockMvc;
        private ProdutoRepository produtoRepository;
        private ObjectMapper objectMapper;

        @Autowired
        public ProdutoControllerIntegracaoTest(MockMvc mockMvc, ProdutoRepository produtoRepository,
                        ObjectMapper objectMapper) {
                this.mockMvc = mockMvc;
                this.produtoRepository = produtoRepository;
                this.objectMapper = objectMapper;
        }

        @BeforeEach
        void limparBanco() {
                produtoRepository.deleteAll();
        }

        @Test
        @DisplayName("Deve criar um produto válido com sucesso")
        void deveCriarProdutoValido() throws Exception {
                // ARRANGE
                String json = """

                                {
                                "nome":"Teclado Gamer",
                                "preco":100.00,
                                "quantidade":1
                                }

                                """;

                // ACT + ASSERT
                mockMvc.perform(post("/produtos").contentType(MediaType.APPLICATION_JSON).content(json))
                                .andExpect(status().isCreated())
                                .andExpect(header().exists("Location"))
                                .andExpect(jsonPath("$.id").isNumber())
                                .andExpect(jsonPath("$.nome").value("Teclado Gamer"));

                // ASSERT DATABASE
                List<Produto> produtos = produtoRepository.findAll();
                assertThat(produtos).hasSize(1);

                assertThat(produtos.get(0).getNome()).isEqualTo("Teclado Gamer");
                assertThat(produtos.get(0).getPreco()).isEqualByComparingTo(new BigDecimal("100.00"));
                assertThat(produtos.get(0).getQuantidade()).isEqualTo(1L);
        }

        @Test
        @DisplayName("Deve criar um produto e conferir que o Location é exatamente /produtos/{id}")
        void deveCriarProdutoEConferirLocation() throws Exception {
                // ARRANGE
                String json = """

                                    {
                                    "nome":"Mouse",
                                    "preco":50.00,
                                    "quantidade":200
                                    }

                                """;

                // ACT + ASSERT
                MvcResult resultado = mockMvc
                                .perform(post("/produtos").contentType(MediaType.APPLICATION_JSON).content(json))
                                .andExpect(status().isCreated())
                                .andReturn();

                // ASSERT DATABASE
                List<Produto> produtos = produtoRepository.findAll();
                assertThat(produtos).hasSize(1);

                Produto produto = produtos.get(0);

                Long idGerado = produto.getId();
                String location = resultado.getResponse().getHeader("Location");

                assertThat(location).isEqualTo("/produtos/" + idGerado);
        }

        @Test
        @DisplayName("GET /produtos deve retornar 200 e lista vazia quando não houver produtos")
        void deveRetornarListaVaziaQuandoNaoHouverProdutos() throws Exception {
                // ARRANGE
                // nothing

                // ACT + ASSERT
                mockMvc.perform(get("/produtos"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isEmpty())
                                .andExpect(jsonPath("$").isArray());
        }

        @Test
        @DisplayName("GET /produtos deve retornar 200 e lista com 3 produtos")
        void deveRetornarTresProdutosAoFazerGet() throws Exception {
                // ARRANGE
                produtoRepository.save(new Produto("Mouse", new BigDecimal("50.00"), 50));
                produtoRepository.save(new Produto("Teclado", new BigDecimal("50.00"), 50));
                produtoRepository.save(new Produto("Monitor", new BigDecimal("50.00"), 50));

                // ACT + ASSERT
                mockMvc.perform(get("/produtos"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$", hasSize(3)))
                                .andExpect(jsonPath("$[*].nome", containsInAnyOrder("Mouse", "Teclado", "Monitor")));
        }

        @Test
        @DisplayName("Deve retornar um produto com 200 e conferir os campos ao fazer GET")
        void deveRetornar200EconferirCampos() throws Exception {
                // ARRANGE
                produtoRepository.save(new Produto("Mouse", new BigDecimal("50.00"), 50));

                List<Produto> produtos = produtoRepository.findAll();
                Produto banco = produtos.get(0);

                // ACT + ASSERT
                mockMvc.perform(get("/produtos/" + banco.getId()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(banco.getId()))
                                .andExpect(jsonPath("$.nome").value(banco.getNome()))
                                .andExpect(jsonPath("$.preco").value(banco.getPreco()))
                                .andExpect(jsonPath("$.quantidade").value(banco.getQuantidade()));
        }

}
