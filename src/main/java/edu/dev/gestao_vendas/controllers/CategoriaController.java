package edu.dev.gestao_vendas.controllers;

import edu.dev.gestao_vendas.dto.categoria.CategoriaRequestDTO;
import edu.dev.gestao_vendas.dto.categoria.CategoriaResponseDTO;
import edu.dev.gestao_vendas.entity.Categoria;
import edu.dev.gestao_vendas.services.CategoriaService;
import javax.validation.Valid;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Tag(name = "Categoria")
@RestController
@RequestMapping("/categoria")
public class CategoriaController {

    @Autowired
    private CategoriaService categoriaService;

    @Operation(summary = "Listar")
    @GetMapping
    public List<CategoriaResponseDTO> listAll() {

        return categoriaService.listAll().stream()
                .map(categoria -> CategoriaResponseDTO.converterParaCategoriaDTO(categoria))
                .collect(Collectors.toList());
    }

    @Operation(summary = "Listar por código")
    @GetMapping("/{codigo}")
    public ResponseEntity<CategoriaResponseDTO> getById(@PathVariable Long codigo) {
        Optional<Categoria> categoria = categoriaService.getByCodigo(codigo);
        return categoria.isPresent()
                ? ResponseEntity.ok(CategoriaResponseDTO.converterParaCategoriaDTO(categoria.get()))
                : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Salvar")
    @PostMapping
    public ResponseEntity<CategoriaResponseDTO> salvar(@Valid @RequestBody CategoriaRequestDTO categoriaDto) {
        Categoria categoriaSalva = categoriaService.salvar(categoriaDto.converterParaEntidade());
        return ResponseEntity.status(HttpStatus.CREATED).body(CategoriaResponseDTO.converterParaCategoriaDTO(categoriaSalva));
    }
    @Operation(summary = "Atualizar")
    @PutMapping("/{codigo}")
    public ResponseEntity<CategoriaResponseDTO> atualizar(@PathVariable Long codigo, @Valid @RequestBody CategoriaRequestDTO categoriaDto) {
        Categoria categoriaAtualizada = categoriaService.atualizar(codigo, categoriaDto.converterParaEntidade(codigo));
        return ResponseEntity.ok(CategoriaResponseDTO.converterParaCategoriaDTO(categoriaAtualizada));
    }

    @Operation(summary = "Excluir")
    @DeleteMapping("/{codigo}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long codigo) {
        categoriaService.excluir(codigo);
    }

}
