package com.oficina.api.controller;

import com.oficina.api.dto.EnderecoRequest;
import com.oficina.api.dto.EnderecoResponse;
import com.oficina.api.service.EnderecoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/enderecos")
@RequiredArgsConstructor
public class EnderecoController {

    private final EnderecoService service;

    @PostMapping
    public ResponseEntity<EnderecoResponse> cadastrar(@RequestBody @Valid EnderecoRequest req,
                                                      UriComponentsBuilder uriBuilder) {
        EnderecoResponse e = service.cadastrar(req);
        var uri = uriBuilder.path("/enderecos/{id}").buildAndExpand(e.id()).toUri();
        return ResponseEntity.created(uri).body(e);
    }

    @GetMapping
    public List<EnderecoResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public EnderecoResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public EnderecoResponse atualizar(@PathVariable Long id,
                                      @RequestBody @Valid EnderecoRequest req) {
        return service.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
