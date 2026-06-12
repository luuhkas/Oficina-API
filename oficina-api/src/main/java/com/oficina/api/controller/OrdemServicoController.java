package com.oficina.api.controller;

import com.oficina.api.dto.*;
import com.oficina.api.enums.StatusOS;
import com.oficina.api.service.OrdemServicoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/ordens-servico")
@RequiredArgsConstructor
public class OrdemServicoController {

    private final OrdemServicoService service;

    // -------- CRUD principal --------

    @PostMapping
    public ResponseEntity<OrdemServicoResponse> cadastrar(@RequestBody @Valid CriarOrdemServicoRequest req,
                                                          UriComponentsBuilder uriBuilder) {
        OrdemServicoResponse os = service.cadastrar(req);
        var uri = uriBuilder.path("/ordens-servico/{id}").buildAndExpand(os.id()).toUri();
        return ResponseEntity.created(uri).body(os);
    }

    @GetMapping
    public List<OrdemServicoResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public OrdemServicoResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @GetMapping("/numero/{numero}")
    public OrdemServicoResponse buscarPorNumero(@PathVariable String numero) {
        return service.buscarPorNumero(numero);
    }

    @GetMapping("/status/{status}")
    public List<OrdemServicoResponse> buscarPorStatus(@PathVariable StatusOS status) {
        return service.buscarPorStatus(status);
    }

    @GetMapping("/cliente/{clienteId}")
    public List<OrdemServicoResponse> buscarPorCliente(@PathVariable Long clienteId) {
        return service.buscarPorCliente(clienteId);
    }

    @GetMapping("/veiculo/{veiculoId}")
    public List<OrdemServicoResponse> buscarPorVeiculo(@PathVariable Long veiculoId) {
        return service.buscarPorVeiculo(veiculoId);
    }

    @GetMapping("/periodo")
    public List<OrdemServicoResponse> buscarPorPeriodo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        return service.buscarPorPeriodo(inicio, fim);
    }

    @PutMapping("/{id}")
    public OrdemServicoResponse atualizar(@PathVariable Long id,
                                          @RequestBody @Valid AtualizarOrdemServicoRequest req) {
        return service.atualizar(id, req);
    }

    @PutMapping("/{id}/status")
    public OrdemServicoResponse mudarStatus(@PathVariable Long id,
                                            @RequestBody @Valid MudarStatusOSRequest req) {
        return service.mudarStatus(id, req.status());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

    // -------- Sub-recurso: itens --------

    @PostMapping("/{id}/itens")
    public ResponseEntity<ItemOSResponse> adicionarItem(@PathVariable Long id,
                                                        @RequestBody @Valid AdicionarItemOSRequest req) {
        return ResponseEntity.status(201).body(service.adicionarItem(id, req));
    }

    @GetMapping("/{id}/itens")
    public List<ItemOSResponse> listarItens(@PathVariable Long id) {
        return service.listarItens(id);
    }

    @DeleteMapping("/{id}/itens/{itemId}")
    public ResponseEntity<Void> removerItem(@PathVariable Long id, @PathVariable Long itemId) {
        service.removerItem(id, itemId);
        return ResponseEntity.noContent().build();
    }

    // -------- Sub-recurso: pagamentos --------

    @PostMapping("/{id}/pagamentos")
    public ResponseEntity<PagamentoResponse> registrarPagamento(@PathVariable Long id,
                                                                @RequestBody @Valid RegistrarPagamentoRequest req) {
        return ResponseEntity.status(201).body(service.registrarPagamento(id, req));
    }

    @GetMapping("/{id}/pagamentos")
    public List<PagamentoResponse> listarPagamentos(@PathVariable Long id) {
        return service.listarPagamentos(id);
    }

    @DeleteMapping("/{id}/pagamentos/{pagamentoId}")
    public ResponseEntity<Void> removerPagamento(@PathVariable Long id, @PathVariable Long pagamentoId) {
        service.removerPagamento(id, pagamentoId);
        return ResponseEntity.noContent().build();
    }
}
