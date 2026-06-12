package com.oficina.api.controller;

import com.oficina.api.dto.FornecedorRequest;
import com.oficina.api.dto.FornecedorResponse;
import com.oficina.api.service.FornecedorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/fornecedores")
@RequiredArgsConstructor
public class FornecedorController {

    private final FornecedorService service;

    @PostMapping
    public ResponseEntity<FornecedorResponse> cadastrar(@RequestBody @Valid FornecedorRequest req,
                                                        UriComponentsBuilder uriBuilder) {
        FornecedorResponse f = service.cadastrar(req);
        var uri = uriBuilder.path("/fornecedores/{id}").buildAndExpand(f.id()).toUri();
        return ResponseEntity.created(uri).body(f);
    }

    @GetMapping
    public List<FornecedorResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public FornecedorResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @GetMapping("/cnpj/{cnpj}")
    public FornecedorResponse buscarPorCnpj(@PathVariable String cnpj) {
        return service.buscarPorCnpj(cnpj);
    }

    @GetMapping("/busca")
    public List<FornecedorResponse> buscarPorRazaoSocial(@RequestParam String razaoSocial) {
        return service.buscarPorRazaoSocial(razaoSocial);
    }

    @PutMapping("/{id}")
    public FornecedorResponse atualizar(@PathVariable Long id,
                                        @RequestBody @Valid FornecedorRequest req) {
        return service.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
