package com.oficina.api.service;

import com.oficina.api.dto.VeiculoRequest;
import com.oficina.api.dto.VeiculoResponse;
import com.oficina.api.entity.Veiculo;
import com.oficina.api.exception.RecursoNaoEncontradoException;
import com.oficina.api.exception.RegraNegocioException;
import com.oficina.api.repository.ClienteRepository;
import com.oficina.api.repository.VeiculoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VeiculoService {

    private final VeiculoRepository repo;
    private final ClienteRepository clienteRepo;

    @Transactional
    public VeiculoResponse cadastrar(VeiculoRequest req) {
        String placa = req.placa().toUpperCase();
        if (repo.existsByPlaca(placa)) {
            throw new RegraNegocioException("Ja existe veiculo com placa " + placa);
        }
        Veiculo v = new Veiculo();
        aplicarDados(v, req);
        return VeiculoResponse.from(repo.save(v));
    }

    @Transactional(readOnly = true)
    public List<VeiculoResponse> listar() {
        return repo.findAll().stream().map(VeiculoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public VeiculoResponse buscarPorId(Long id) {
        return VeiculoResponse.from(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public VeiculoResponse buscarPorPlaca(String placa) {
        return VeiculoResponse.from(repo.findByPlaca(placa.toUpperCase())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veiculo com placa " + placa + " nao encontrado")));
    }

    @Transactional(readOnly = true)
    public List<VeiculoResponse> buscarPorCliente(Long clienteId) {
        if (!clienteRepo.existsById(clienteId)) {
            throw new RecursoNaoEncontradoException("Cliente", clienteId);
        }
        return repo.findByClienteId(clienteId).stream().map(VeiculoResponse::from).toList();
    }

    @Transactional
    public VeiculoResponse atualizar(Long id, VeiculoRequest req) {
        Veiculo v = buscarEntidade(id);
        String novaPlaca = req.placa().toUpperCase();
        if (!v.getPlaca().equals(novaPlaca) && repo.existsByPlaca(novaPlaca)) {
            throw new RegraNegocioException("Ja existe outro veiculo com placa " + novaPlaca);
        }
        aplicarDados(v, req);
        return VeiculoResponse.from(repo.save(v));
    }

    @Transactional
    public void excluir(Long id) {
        repo.delete(buscarEntidade(id));
    }

    private Veiculo buscarEntidade(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veiculo", id));
    }

    private void aplicarDados(Veiculo v, VeiculoRequest req) {
        v.setPlaca(req.placa().toUpperCase());
        v.setMarca(req.marca());
        v.setModelo(req.modelo());
        v.setAno(req.ano());
        v.setCor(req.cor());
        v.setKm(req.km());
        v.setCliente(clienteRepo.findById(req.clienteId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", req.clienteId())));
    }
}
