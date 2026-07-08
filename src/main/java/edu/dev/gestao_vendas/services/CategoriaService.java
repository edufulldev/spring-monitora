package edu.dev.gestao_vendas.services;

import edu.dev.gestao_vendas.entity.Categoria;
import edu.dev.gestao_vendas.exceptions.RegraNegocioException;
import edu.dev.gestao_vendas.repository.CategoriaRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoriaService {

    @Autowired
    private CategoriaRepository categoriaRepository;

    public List<Categoria> listAll() {
        return categoriaRepository.findAll();
    }

    public Optional<Categoria> getByCodigo(Long codigo) {
        return categoriaRepository.findById(codigo);
    }

    public Categoria salvar(Categoria categoria) {
        validarCategoriaDuplicada(categoria);
        return categoriaRepository.save(categoria);
    }

    public Categoria atualizar(Long codigo, Categoria categoria) {
        Categoria categoriaSalvar = validarCategoria(codigo);
        validarCategoriaDuplicada(categoria);
        BeanUtils.copyProperties(categoria, categoriaSalvar, "codigo");
        return categoriaRepository.save(categoriaSalvar);
    }

    public void excluir(Long codigo) {
        categoriaRepository.deleteById(codigo);
    }

    private Categoria validarCategoria(Long codigo) {
        Optional<Categoria> categoria = getByCodigo(codigo);
        if(categoria.isEmpty()) {
            throw new EmptyResultDataAccessException(1);
        }
        return categoria.get();
    }

    private void validarCategoriaDuplicada(Categoria categoria) {
        Categoria categoriaEncontrada = categoriaRepository.findByNome(categoria.getNome());

        if(categoriaEncontrada != null && categoriaEncontrada.getCodigo() != categoria.getCodigo()) {
            throw new RegraNegocioException(String.format("A categoria %s está cadastrada", categoria.getNome().toUpperCase()));
        }
    }

}
