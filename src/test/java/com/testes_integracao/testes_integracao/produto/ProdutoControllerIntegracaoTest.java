package com.testes_integracao.testes_integracao.produto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

        // HAPPY PATH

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
        void deveRetornar200ListaVaziaQuandoNaoHouverProdutos() throws Exception {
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
        void deveRetornar200TresProdutosAoFazerGet() throws Exception {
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
                Produto banco = produtoRepository.save(new Produto("Mouse", new BigDecimal("50.00"), 50));

                // ACT + ASSERT
                MvcResult resultado = mockMvc.perform(get("/produtos/" + banco.getId()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(banco.getId()))
                                .andExpect(jsonPath("$.nome").value(banco.getNome()))
                                .andExpect(jsonPath("$.quantidade").value(banco.getQuantidade()))
                                .andReturn();

                Produto produtoRetornado = objectMapper.readValue(resultado.getResponse().getContentAsString(),
                                Produto.class);
                assertThat(produtoRetornado.getPreco()).isEqualByComparingTo(banco.getPreco());
        }

        @Test
        @DisplayName("Deve atualizar produto existente e retornar 200")
        void deveAtualizarProdutoExistenteRetorna200() throws Exception {
                // ARRANGE
                Produto salvo = produtoRepository.save(new Produto("Mouse", new BigDecimal("50.00"), 50));
                String json = """
                                        {
                                        "nome":"Mouse Gamer",
                                        "preco":70.00,
                                        "quantidade":100
                                        }
                                """;

                // ACT + ASSERT
                MvcResult resultado = mockMvc.perform(put("/produtos/" + salvo.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                                .andExpect(status().isOk())
                                .andReturn();

                // ASSERT DATABASE
                Produto atualizado = produtoRepository.findById(salvo.getId())
                                .orElseThrow();
                Produto retornado = objectMapper.readValue(resultado.getResponse().getContentAsString(), Produto.class);

                assertThat(retornado.getPreco()).isEqualByComparingTo(new BigDecimal("70.00"));
                assertThat(retornado.getNome()).isEqualTo("Mouse Gamer");
                assertThat(retornado.getQuantidade()).isEqualByComparingTo(100);

                assertThat(atualizado.getPreco()).isEqualByComparingTo(new BigDecimal("70.00"));
                assertThat(atualizado.getNome()).isEqualTo("Mouse Gamer");
                assertThat(atualizado.getQuantidade()).isEqualByComparingTo(100);
        }

        @Test
        @DisplayName("Deve deletar um produto existente, retornar 204 e banco vazio")
        void deveDeletarProdutoRetorna204() throws Exception {
                // ARRANGE
                Produto salvo = produtoRepository.save(new Produto("Mouse", new BigDecimal("50.00"), 50));

                // ACT + ASSERT
                mockMvc.perform(delete("/produtos/" + salvo.getId()))
                                .andExpect(status().isNoContent());

                // ASSERT DATABASE
                List<Produto> banco = produtoRepository.findAll();

                assertThat(banco).isEmpty();
        }

        // SAD PATH 404
        @Test
        @DisplayName("Deve retornar 404 ao buscar produto inexistente")
        void deveRetornarRecursoNaoEncontrado404() throws Exception {
                // ARRANGE
                // DESNECESSÁRIO

                // ACT + ASSERT
                mockMvc.perform(get("/produtos/999999"))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.erro").value("Produto com id 999999 não encontrado"));

        }

        @Test
        @DisplayName("Deve retornar 404 ao fazer PUT em produto inexistente com dados válidos")
        void deveRetornar404PutProdutoInexistente() throws Exception {
                // ARRANGE
                String json = """
                                        {
                                        "nome":"Mouse Gamer",
                                        "preco":70.00,
                                        "quantidade":100
                                        }
                                """;

                // ACT + ASSERT
                mockMvc.perform(put("/produtos/999999").contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.erro").value("Produto com id 999999 não encontrado"));

                // ASSERT DATABASE
                List<Produto> banco = produtoRepository.findAll();
                assertThat(banco).isEmpty();
        }

        @Test
        @DisplayName("Deve retornar 404 ao fazer DELETE em produto inexistente")
        void deveRetornar404DeleteProdutoInexiste() throws Exception {
                // ARRANGE
                // DESNECESSÁRIO

                // ACT + ASSERT
                mockMvc.perform(delete("/produtos/999999"))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.erro").value("Produto com id 999999 não encontrado"));
        }
}
