package com.oficina.api.controller;

import com.oficina.api.dto.ServicoRequest;
import com.oficina.api.dto.ServicoResponse;
import com.oficina.api.service.ServicoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/servicos")
@RequiredArgsConstructor
public class ServicoController {

    private final ServicoService service;

    @PostMapping
    public ResponseEntity<ServicoResponse> cadastrar(@RequestBody @Valid ServicoRequest req,
                                                     UriComponentsBuilder uriBuilder) {
        ServicoResponse s = service.cadastrar(req);
        var uri = uriBuilder.path("/servicos/{id}").buildAndExpand(s.id()).toUri();
        return ResponseEntity.created(uri).body(s);
    }

    @GetMapping
    public List<ServicoResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public ServicoResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @GetMapping("/busca")
    public List<ServicoResponse> buscarPorNome(@RequestParam String nome) {
        return service.buscarPorNome(nome);
    }

    @GetMapping("/categoria/{categoriaId}")
    public List<ServicoResponse> buscarPorCategoria(@PathVariable Long categoriaId) {
        return service.buscarPorCategoria(categoriaId);
    }

    @PutMapping("/{id}")
    public ServicoResponse atualizar(@PathVariable Long id,
                                     @RequestBody @Valid ServicoRequest req) {
        return service.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
