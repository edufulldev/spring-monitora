package edu.dev.gestao_vendas.controllers;

import edu.dev.gestao_vendas.dto.cliente.ClienteRequestDTO;
import edu.dev.gestao_vendas.dto.cliente.ClienteResponseDTO;
import edu.dev.gestao_vendas.entity.Cliente;
import edu.dev.gestao_vendas.services.ClienteService;
import io.swagger.annotations.Api;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Api(tags = "cliente")
@RestController
@RequestMapping("/cliente")
public class ClienteController {

    @Autowired
    private ClienteService clienteService;

    @Operation(summary = "Listar todos clientes")
    @GetMapping
    public List<ClienteResponseDTO> listAll() {

        return clienteService.listAll()
                .stream()
                .map(cliente -> ClienteResponseDTO.converterParaClienteDTO(cliente))
                .collect(Collectors.toList());
    }

    @Operation(summary = "Listar cliente por ID")
    @GetMapping("/{codigo}")
    public ResponseEntity<ClienteResponseDTO> getById(@PathVariable Long codigo) {
        Optional<Cliente> cliente = clienteService.getByCodigo(codigo);
        return cliente.isPresent() ? ResponseEntity.ok(ClienteResponseDTO.converterParaClienteDTO(cliente.get()))
                : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Salvar Cliente ")
    @PostMapping
    public ResponseEntity<ClienteResponseDTO> salvar(@Valid @RequestBody ClienteRequestDTO clienteDto) {
        Cliente clienteSalvo = clienteService.salvar(clienteDto.converterParaEntidade());
        return ResponseEntity.status(HttpStatus.CREATED).body(ClienteResponseDTO.converterParaClienteDTO(clienteSalvo));
    }

    @PutMapping("/{codigo}")
    public ResponseEntity<ClienteResponseDTO> atualizar(@PathVariable Long codigo, @Valid @RequestBody ClienteRequestDTO clienteDto) {
        Cliente clienteAtualizado = clienteService.atualizar(codigo, clienteDto.converterParaEntidade(codigo));
        return ResponseEntity.ok(ClienteResponseDTO.converterParaClienteDTO(clienteAtualizado));
    }

    @Operation(summary = "Deletar cliente")
    @DeleteMapping("/{codigo}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long codigo) {
        clienteService.deletar(codigo);
    }
}
