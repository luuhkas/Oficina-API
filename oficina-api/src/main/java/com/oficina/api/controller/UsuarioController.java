package com.oficina.api.controller;

import com.oficina.api.dto.UsuarioRequest;
import com.oficina.api.dto.UsuarioResponse;
import com.oficina.api.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService service;

    @PostMapping
    public ResponseEntity<UsuarioResponse> cadastrar(@RequestBody @Valid UsuarioRequest req,
                                                     UriComponentsBuilder uriBuilder) {
        UsuarioResponse u = service.cadastrar(req);
        var uri = uriBuilder.path("/usuarios/{id}").buildAndExpand(u.id()).toUri();
        return ResponseEntity.created(uri).body(u);
    }

    @GetMapping
    public List<UsuarioResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public UsuarioResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @GetMapping("/email/{email}")
    public UsuarioResponse buscarPorEmail(@PathVariable String email) {
        return service.buscarPorEmail(email);
    }

    @PutMapping("/{id}")
    public UsuarioResponse atualizar(@PathVariable Long id,
                                     @RequestBody @Valid UsuarioRequest req) {
        return service.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
