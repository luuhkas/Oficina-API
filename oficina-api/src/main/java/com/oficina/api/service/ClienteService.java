package com.oficina.api.service;

import com.oficina.api.dto.ClienteRequest;
import com.oficina.api.dto.ClienteResponse;
import com.oficina.api.entity.Cliente;
import com.oficina.api.entity.Endereco;
import com.oficina.api.exception.RecursoNaoEncontradoException;
import com.oficina.api.exception.RegraNegocioException;
import com.oficina.api.repository.ClienteRepository;
import com.oficina.api.repository.EnderecoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository repo;
    private final EnderecoRepository enderecoRepo;

    @Transactional
    public ClienteResponse cadastrar(ClienteRequest req) {
        if (repo.existsByCpfCnpj(req.cpfCnpj())) {
            throw new RegraNegocioException("Ja existe cliente com CPF/CNPJ " + req.cpfCnpj());
        }
        Cliente c = new Cliente();
        aplicarDados(c, req);
        return ClienteResponse.from(repo.save(c));
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return repo.findAll().stream().map(ClienteResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse buscarPorId(Long id) {
        return ClienteResponse.from(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public ClienteResponse buscarPorCpfCnpj(String cpfCnpj) {
        return ClienteResponse.from(repo.findByCpfCnpj(cpfCnpj)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente com CPF/CNPJ " + cpfCnpj + " nao encontrado")));
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> buscarPorNome(String nome) {
        return repo.findByNomeContainingIgnoreCase(nome).stream().map(ClienteResponse::from).toList();
    }

    @Transactional
    public ClienteResponse atualizar(Long id, ClienteRequest req) {
        Cliente c = buscarEntidade(id);
        if (!c.getCpfCnpj().equals(req.cpfCnpj()) && repo.existsByCpfCnpj(req.cpfCnpj())) {
            throw new RegraNegocioException("Ja existe outro cliente com CPF/CNPJ " + req.cpfCnpj());
        }
        aplicarDados(c, req);
        return ClienteResponse.from(repo.save(c));
    }

    @Transactional
    public void excluir(Long id) {
        repo.delete(buscarEntidade(id));
    }

    private Cliente buscarEntidade(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", id));
    }

    private void aplicarDados(Cliente c, ClienteRequest req) {
        c.setNome(req.nome());
        c.setCpfCnpj(req.cpfCnpj());
        c.setTelefone(req.telefone());
        c.setEmail(req.email());
        c.setEndereco(buscarEndereco(req.enderecoId()));
    }

    private Endereco buscarEndereco(Long id) {
        if (id == null) return null;
        return enderecoRepo.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Endereco", id));
    }
}
