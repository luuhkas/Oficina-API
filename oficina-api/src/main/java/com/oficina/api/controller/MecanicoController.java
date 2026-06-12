package com.oficina.api.controller;

import com.oficina.api.dto.MecanicoRequest;
import com.oficina.api.dto.MecanicoResponse;
import com.oficina.api.service.MecanicoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/mecanicos")
@RequiredArgsConstructor
public class MecanicoController {

    private final MecanicoService service;

    @PostMapping
    public ResponseEntity<MecanicoResponse> cadastrar(@RequestBody @Valid MecanicoRequest req,
                                                      UriComponentsBuilder uriBuilder) {
        MecanicoResponse m = service.cadastrar(req);
        var uri = uriBuilder.path("/mecanicos/{id}").buildAndExpand(m.id()).toUri();
        return ResponseEntity.created(uri).body(m);
    }

    @GetMapping
    public List<MecanicoResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public MecanicoResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @GetMapping("/ativos")
    public List<MecanicoResponse> listarAtivos() {
        return service.listarAtivos();
    }

    @GetMapping("/especialidade")
    public List<MecanicoResponse> buscarPorEspecialidade(@RequestParam String especialidade) {
        return service.buscarPorEspecialidade(especialidade);
    }

    @PutMapping("/{id}")
    public MecanicoResponse atualizar(@PathVariable Long id,
                                      @RequestBody @Valid MecanicoRequest req) {
        return service.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
