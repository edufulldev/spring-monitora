package edu.dev.gestao_vendas.services;

import edu.dev.gestao_vendas.dto.venda.ClienteVendaResponseDTO;
import edu.dev.gestao_vendas.dto.venda.ItemVendaRequestDTO;
import edu.dev.gestao_vendas.dto.venda.VendaRequestDTO;
import edu.dev.gestao_vendas.dto.venda.VendaResponseDTO;
import edu.dev.gestao_vendas.entity.Cliente;
import edu.dev.gestao_vendas.entity.ItemVenda;
import edu.dev.gestao_vendas.entity.Produto;
import edu.dev.gestao_vendas.entity.Venda;
import edu.dev.gestao_vendas.exceptions.RegraNegocioException;
import edu.dev.gestao_vendas.repository.ItemVendaRepository;
import edu.dev.gestao_vendas.repository.VendaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class VendaServico extends AbstractVendaServico{

    private ClienteService clienteService;
    private VendaRepository vendaRepository;
    private ItemVendaRepository itemVendaRepository;
    private ProdutoService produtoService;

    @Autowired
    public VendaServico(
            ClienteService clienteService,
            ProdutoService produtoService,
            VendaRepository vendaRepository,
            ItemVendaRepository itemVendaRepository) {
        this.clienteService = clienteService;
        this.produtoService = produtoService;
        this.vendaRepository = vendaRepository;
        this.itemVendaRepository = itemVendaRepository;
    }

    public ClienteVendaResponseDTO listasVendaCliente(Long codigoCliente) {
       Cliente cliente = validarClienteVendaExiste(codigoCliente);
        List<VendaResponseDTO> vendaResponseDtoList = vendaRepository.findByClienteCodigo(codigoCliente).stream()
                .map(venda -> criandoVendaResponseDTO(venda, itemVendaRepository.findByVendaPorCodigo(venda.getCodigo())))
                .collect(Collectors.toList());
        return new ClienteVendaResponseDTO(cliente.getNome(), vendaResponseDtoList);
    }

    public ClienteVendaResponseDTO listarVendaPorCodigo(Long codigoVenda) {
        Venda venda = validarVendaExiste(codigoVenda);
        List<ItemVenda> itensVendaList = itemVendaRepository.findByVendaPorCodigo(venda.getCodigo());
        return retornandoClienteVendaResponseDTO(venda, itensVendaList);
    }
    @Transactional(propagation = Propagation.REQUIRED, readOnly = false, rollbackFor = Exception.class)
    public ClienteVendaResponseDTO salvar(Long codigoCliente, VendaRequestDTO vendaDto) {
        Cliente cliente = validarClienteVendaExiste(codigoCliente);
        validarProdutoExisteEAtualizarQuantidade(vendaDto.getItensVendaDto());
        Venda vendaSalva = salvarVenda(cliente, vendaDto);
        return retornandoClienteVendaResponseDTO(vendaSalva, itemVendaRepository.findByVendaPorCodigo(vendaSalva.getCodigo()));
    }
    @Transactional(propagation = Propagation.REQUIRED, readOnly = false, rollbackFor = Exception.class)
    public void deletar(Long codigoVenda) {
        validarVendaExiste(codigoVenda);
        List<ItemVenda> itensVenda = itemVendaRepository.findByVendaPorCodigo(codigoVenda);
        validarProdutoExisteEDevolverEstoque(itensVenda);
        itemVendaRepository.deleteAll(itensVenda);
        vendaRepository.deleteById(codigoVenda);
    }

    public ClienteVendaResponseDTO atualizar(Long codigoVenda, Long codigoCliente, VendaRequestDTO vendaDto) {
        validarVendaExiste(codigoVenda);
        Cliente cliente = validarClienteVendaExiste(codigoCliente);
        List<ItemVenda> itensVendaList = itemVendaRepository.findByVendaPorCodigo(codigoVenda);
        validarProdutoExisteEDevolverEstoque(itensVendaList);
        validarProdutoExisteEAtualizarQuantidade(vendaDto.getItensVendaDto());
        itemVendaRepository.deleteAll(itensVendaList);
        Venda vendaAtulalizada = atualizarVenda(codigoVenda, cliente, vendaDto);
        return retornandoClienteVendaResponseDTO(vendaAtulalizada, itemVendaRepository.findByVendaPorCodigo(vendaAtulalizada.getCodigo()));
    }

    private void validarProdutoExisteEDevolverEstoque(List<ItemVenda> itensVenda) {
        itensVenda.forEach(item -> {
            Produto produto = produtoService.validarProdutoExiste(item.getCodigo());
            produto.setQuantidade(produto.getQuantidade() + item.getQuantidade());
            produtoService.atualizarQuantidadeEmEstoque(produto);
        });
    }

    private Venda salvarVenda(Cliente cliente, VendaRequestDTO vendaDto) {
        Venda vendaSalva = vendaRepository.save(new Venda(vendaDto.getData(), cliente));
        vendaDto.getItensVendaDto()
                .stream()
                .map(itemVendaDto -> criandoItemVenda(itemVendaDto, vendaSalva))
                .forEach(itemVendaRepository::save);
        return vendaSalva;
    }

    private Venda atualizarVenda(Long codigoVenda, Cliente cliente, VendaRequestDTO vendaDto) {
        Venda vendaSalva = vendaRepository.save(new Venda(codigoVenda, vendaDto.getData(), cliente));
        vendaDto.getItensVendaDto()
                .stream()
                .map(itemVendaDto -> criandoItemVenda(itemVendaDto, vendaSalva))
                .forEach(itemVendaRepository::save);
        return vendaSalva;
    }

    private void validarProdutoExisteEAtualizarQuantidade(List<ItemVendaRequestDTO> itensVendaDto) {
        itensVendaDto.forEach(item ->  {
            Produto produto = produtoService.validarProdutoExiste(item.getCodigoProduto());
            validarQuantidadeProdutoExiste(produto, item.getQuantidade());
            produto.setQuantidade(produto.getQuantidade() - item.getQuantidade());
            produtoService.atualizarQuantidadeEmEstoque(produto);
        });
    }

    private Venda validarVendaExiste(Long codigoVenda) {
        Optional<Venda> venda = vendaRepository.findById(codigoVenda);
        if(venda.isEmpty()) {
            throw new RegraNegocioException(String.format("venda de código %s não foi encontrada", codigoVenda));
        }
        return venda.get();
    }

    private Cliente validarClienteVendaExiste(Long codigoCliente) {
        Optional<Cliente> cliente = clienteService.getByCodigo(codigoCliente);
        if (cliente.isEmpty()) {
            throw new RegraNegocioException(String.format("O cliente de código %s informado nao existe", codigoCliente));
        }
        return cliente.get();
    }

    private void validarQuantidadeProdutoExiste(Produto produto, Integer qtdeVendaDto) {
        if(!(produto.getQuantidade() >= qtdeVendaDto)) {
            throw new RegraNegocioException(String.format("A quantidade %s informada para o produto %s não está disponível",
                    qtdeVendaDto, produto.getDescricao()));
        }
    }

}
