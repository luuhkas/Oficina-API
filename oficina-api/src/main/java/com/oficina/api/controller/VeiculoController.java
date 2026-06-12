package com.oficina.api.controller;

import com.oficina.api.dto.VeiculoRequest;
import com.oficina.api.dto.VeiculoResponse;
import com.oficina.api.service.VeiculoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/veiculos")
@RequiredArgsConstructor
public class VeiculoController {

    private final VeiculoService service;

    @PostMapping
    public ResponseEntity<VeiculoResponse> cadastrar(@RequestBody @Valid VeiculoRequest req,
                                                     UriComponentsBuilder uriBuilder) {
        VeiculoResponse v = service.cadastrar(req);
        var uri = uriBuilder.path("/veiculos/{id}").buildAndExpand(v.id()).toUri();
        return ResponseEntity.created(uri).body(v);
    }

    @GetMapping
    public List<VeiculoResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public VeiculoResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @GetMapping("/placa/{placa}")
    public VeiculoResponse buscarPorPlaca(@PathVariable String placa) {
        return service.buscarPorPlaca(placa);
    }

    @GetMapping("/cliente/{clienteId}")
    public List<VeiculoResponse> buscarPorCliente(@PathVariable Long clienteId) {
        return service.buscarPorCliente(clienteId);
    }

    @PutMapping("/{id}")
    public VeiculoResponse atualizar(@PathVariable Long id,
                                     @RequestBody @Valid VeiculoRequest req) {
        return service.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
