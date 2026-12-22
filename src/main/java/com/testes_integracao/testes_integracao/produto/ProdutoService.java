package com.testes_integracao.testes_integracao.produto;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepository repository;

    public ProdutoService(ProdutoRepository repository) {
        this.repository = repository;
    }

    public List<Produto> listar(String nome) {
        if (nome == null || nome.isBlank()) {
            return repository.findAll();
        }
        return repository.findByNomeContainingIgnoreCase(nome);
    }

    public Produto buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ProdutoNaoEncontradoException(id));
    }

    public Produto criar(Produto produto) {
        validar(produto);
        produto.setId(null);
        return repository.save(produto);
    }

    public Produto atualizar(Long id, Produto dados) {
        Produto existente = buscarPorId(id);
        validar(dados);
        existente.setNome(dados.getNome());
        existente.setPreco(dados.getPreco());
        existente.setQuantidade(dados.getQuantidade());
        return repository.save(existente);
    }

    public void deletar(Long id) {
        Produto existente = buscarPorId(id);
        repository.delete(existente);
    }

    private void validar(Produto produto) {
        if (produto.getNome() == null || produto.getNome().isBlank()) {
            throw new DadosInvalidosException("O nome é obrigatório");
        }
        if (produto.getPreco() == null || produto.getPreco().compareTo(BigDecimal.ZERO) <= 0) {
            throw new DadosInvalidosException("O preço deve ser maior que zero");
        }
        if (produto.getQuantidade() == null || produto.getQuantidade() < 0) {
            throw new DadosInvalidosException("A quantidade não pode ser negativa");
        }
    }
}
