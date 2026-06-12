package com.oficina.api.controller;

import com.oficina.api.dto.PecaRequest;
import com.oficina.api.dto.PecaResponse;
import com.oficina.api.service.PecaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/pecas")
@RequiredArgsConstructor
public class PecaController {

    private final PecaService service;

    @PostMapping
    public ResponseEntity<PecaResponse> cadastrar(@RequestBody @Valid PecaRequest req,
                                                  UriComponentsBuilder uriBuilder) {
        PecaResponse p = service.cadastrar(req);
        var uri = uriBuilder.path("/pecas/{id}").buildAndExpand(p.id()).toUri();
        return ResponseEntity.created(uri).body(p);
    }

    @GetMapping
    public List<PecaResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public PecaResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @GetMapping("/busca")
    public List<PecaResponse> buscarPorNome(@RequestParam String nome) {
        return service.buscarPorNome(nome);
    }

    @GetMapping("/categoria/{categoriaId}")
    public List<PecaResponse> buscarPorCategoria(@PathVariable Long categoriaId) {
        return service.buscarPorCategoria(categoriaId);
    }

    @GetMapping("/fornecedor/{fornecedorId}")
    public List<PecaResponse> buscarPorFornecedor(@PathVariable Long fornecedorId) {
        return service.buscarPorFornecedor(fornecedorId);
    }

    @PutMapping("/{id}")
    public PecaResponse atualizar(@PathVariable Long id,
                                  @RequestBody @Valid PecaRequest req) {
        return service.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
