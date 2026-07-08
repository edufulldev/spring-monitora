package edu.dev.gestao_vendas.controllers;

import edu.dev.gestao_vendas.dto.produto.ProdutoRequestDTO;
import edu.dev.gestao_vendas.dto.produto.ProdutoResponseDTO;
import edu.dev.gestao_vendas.entity.Produto;
import edu.dev.gestao_vendas.services.ProdutoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Tag(name = "Produto")
@RestController
@RequestMapping("/categoria{codigoCategoria}/produto")
public class ProdutoController {

    @Autowired
    private ProdutoService produtoService;

    @Operation(summary = "Listar")
    @GetMapping
    public List<ProdutoResponseDTO> listarTodas(@PathVariable Long codigoCategoria) {

        return produtoService.listarTodos(codigoCategoria).stream()
                .map(produto -> ProdutoResponseDTO.convertToProdutoDTO(produto))
                .collect(Collectors.toList());
    }

    @Operation(summary = "Listar por código")
    @GetMapping("/{codigo}")
    public ResponseEntity<ProdutoResponseDTO> buscarPorCodigo(@PathVariable Long codigoCategoria, @PathVariable Long codigo) {
        Optional<Produto> produto = produtoService.buscarPorCodigo(codigo, codigoCategoria);

        return produto.isPresent() ? ResponseEntity.ok(ProdutoResponseDTO.convertToProdutoDTO(produto.get())) : ResponseEntity.notFound().build();
    }
    @Operation(summary = "Salvar")
    @PostMapping
    public ResponseEntity<ProdutoResponseDTO> salvar(@PathVariable Long codigoCategoria,@Valid @RequestBody ProdutoRequestDTO produto) {
        Produto produtoSalvo = produtoService.salvar(codigoCategoria, produto.converterToEntity(codigoCategoria));
        return ResponseEntity.status(HttpStatus.CREATED).body(ProdutoResponseDTO.convertToProdutoDTO(produtoSalvo));
    }

    @Operation(summary = "Atualizar")
    @PutMapping("/{codigoProduto}")
    public ResponseEntity<ProdutoResponseDTO> atualizar(
            @PathVariable Long codigoCategoria,
            @PathVariable Long codigoProduto,
            @Valid @RequestBody ProdutoRequestDTO produto) {
        Produto produtoAtualizado = produtoService.atualizar(codigoCategoria, codigoProduto, produto.converterToEntity(codigoCategoria, codigoProduto));
        return ResponseEntity.ok(ProdutoResponseDTO.convertToProdutoDTO(produtoAtualizado));
    }
    @Operation(summary = "Deletar")
    @DeleteMapping("/{codigoProduto}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long codigoCategoria, @PathVariable Long codigoProduto) {
        produtoService.excluir(codigoCategoria, codigoProduto);
    }

}
