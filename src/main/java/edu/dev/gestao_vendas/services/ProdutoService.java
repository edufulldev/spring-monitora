package edu.dev.gestao_vendas.services;

import edu.dev.gestao_vendas.entity.Produto;
import edu.dev.gestao_vendas.exceptions.RegraNegocioException;
import edu.dev.gestao_vendas.repository.ProdutoRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProdutoService {

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private CategoriaService categoriaService;

    public List<Produto> listarTodos(Long codigoCategoria) {
        return produtoRepository.findByCategoriaCodigo(codigoCategoria);
    }

    public Optional<Produto> buscarPorCodigo(Long codigo, Long codigoCategoria) {
        return produtoRepository.buscarPorCodigo(codigo, codigoCategoria);
    }

    public Produto salvar(Long codigoCategoria, Produto produto) {
        validarCategoriaProdutoExiste(codigoCategoria);
        validarProdutoDuplicado(produto);
        return produtoRepository.save(produto);
    }

    public Produto atualizar(Long codigoCategoria, Long codigoProduto, Produto produto) {
        Produto produtoSalvar = validarProdutoExiste(codigoProduto, codigoCategoria);
        validarProdutoDuplicado(produto);
        validarCategoriaProdutoExiste(codigoCategoria);
        BeanUtils.copyProperties(produto, produtoSalvar, "codigo");
        return produtoRepository.save(produtoSalvar);
    }

    public void excluir(Long codigoCategoria, Long codigoProduto) {
        Produto produto = validarProdutoExiste(codigoProduto, codigoCategoria);
        produtoRepository.delete(produto);
    }

    protected void atualizarQuantidadeEmEstoque(Produto produto) {
        produtoRepository.save(produto);
    }

    protected Produto validarProdutoExiste(Long codigoProduto) {
        Optional<Produto> produto = produtoRepository.findById(codigoProduto);
        if(produto.isEmpty()) {
            throw new RegraNegocioException(String.format("produto de código %s não foi encontrado", codigoProduto));
        }
        return produto.get();
    }

    private Produto validarProdutoExiste(Long codigoProduto, Long codigoCategoria) {
        Optional<Produto> produto = buscarPorCodigo(codigoProduto, codigoCategoria);
        if(produto.isEmpty()) {
            throw new EmptyResultDataAccessException(1);
        }
        return produto.get();
    }
    private void validarProdutoDuplicado(Produto produto) {
        Optional<Produto> produtoPorDescricao = produtoRepository.findByCategoriaCodigoAndDescricao(produto.getCategoria().getCodigo(), produto.getDescricao());
        if(produtoPorDescricao.isPresent() && produtoPorDescricao.get().getCodigo() != produto.getCodigo()) {
            throw new RegraNegocioException(String.format("o produto %s ja'está cadastrado", produto.getDescricao()));
        }
    }

    private void validarCategoriaProdutoExiste(Long codigoCategoria) {
        if(codigoCategoria == null) {
            throw new RegraNegocioException("categoria não pode ser nula");
        }
        if(categoriaService.getByCodigo(codigoCategoria).isEmpty()) {
            throw new RegraNegocioException(String.format("categoria de código %s não existe no cadastro", codigoCategoria));
        }
    }

}
