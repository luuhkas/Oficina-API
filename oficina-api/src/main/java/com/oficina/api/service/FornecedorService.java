package com.oficina.api.service;

import com.oficina.api.dto.FornecedorRequest;
import com.oficina.api.dto.FornecedorResponse;
import com.oficina.api.entity.Endereco;
import com.oficina.api.entity.Fornecedor;
import com.oficina.api.exception.RecursoNaoEncontradoException;
import com.oficina.api.exception.RegraNegocioException;
import com.oficina.api.repository.EnderecoRepository;
import com.oficina.api.repository.FornecedorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FornecedorService {

    private final FornecedorRepository repo;
    private final EnderecoRepository enderecoRepo;

    @Transactional
    public FornecedorResponse cadastrar(FornecedorRequest req) {
        if (repo.existsByCnpj(req.cnpj())) {
            throw new RegraNegocioException("Ja existe fornecedor com CNPJ " + req.cnpj());
        }
        Fornecedor f = new Fornecedor();
        aplicarDados(f, req);
        return FornecedorResponse.from(repo.save(f));
    }

    @Transactional(readOnly = true)
    public List<FornecedorResponse> listar() {
        return repo.findAll().stream().map(FornecedorResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public FornecedorResponse buscarPorId(Long id) {
        return FornecedorResponse.from(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public FornecedorResponse buscarPorCnpj(String cnpj) {
        return FornecedorResponse.from(repo.findByCnpj(cnpj)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fornecedor com CNPJ " + cnpj + " nao encontrado")));
    }

    @Transactional(readOnly = true)
    public List<FornecedorResponse> buscarPorRazaoSocial(String razaoSocial) {
        return repo.findByRazaoSocialContainingIgnoreCase(razaoSocial).stream()
                .map(FornecedorResponse::from).toList();
    }

    @Transactional
    public FornecedorResponse atualizar(Long id, FornecedorRequest req) {
        Fornecedor f = buscarEntidade(id);
        if (!f.getCnpj().equals(req.cnpj()) && repo.existsByCnpj(req.cnpj())) {
            throw new RegraNegocioException("Ja existe outro fornecedor com CNPJ " + req.cnpj());
        }
        aplicarDados(f, req);
        return FornecedorResponse.from(repo.save(f));
    }

    @Transactional
    public void excluir(Long id) {
        repo.delete(buscarEntidade(id));
    }

    private Fornecedor buscarEntidade(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fornecedor", id));
    }

    private void aplicarDados(Fornecedor f, FornecedorRequest req) {
        f.setRazaoSocial(req.razaoSocial());
        f.setCnpj(req.cnpj());
        f.setTelefone(req.telefone());
        f.setEmail(req.email());
        f.setEndereco(buscarEndereco(req.enderecoId()));
    }

    private Endereco buscarEndereco(Long id) {
        if (id == null) return null;
        return enderecoRepo.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Endereco", id));
    }
}
