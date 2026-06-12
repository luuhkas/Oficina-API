package com.oficina.api.controller;

import com.oficina.api.dto.ClienteRequest;
import com.oficina.api.dto.ClienteResponse;
import com.oficina.api.service.ClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService service;

    @PostMapping
    public ResponseEntity<ClienteResponse> cadastrar(@RequestBody @Valid ClienteRequest req,
                                                     UriComponentsBuilder uriBuilder) {
        ClienteResponse c = service.cadastrar(req);
        var uri = uriBuilder.path("/clientes/{id}").buildAndExpand(c.id()).toUri();
        return ResponseEntity.created(uri).body(c);
    }

    @GetMapping
    public List<ClienteResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public ClienteResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @GetMapping("/cpf-cnpj/{valor}")
    public ClienteResponse buscarPorCpfCnpj(@PathVariable String valor) {
        return service.buscarPorCpfCnpj(valor);
    }

    @GetMapping("/busca")
    public List<ClienteResponse> buscarPorNome(@RequestParam String nome) {
        return service.buscarPorNome(nome);
    }

    @PutMapping("/{id}")
    public ClienteResponse atualizar(@PathVariable Long id,
                                     @RequestBody @Valid ClienteRequest req) {
        return service.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
