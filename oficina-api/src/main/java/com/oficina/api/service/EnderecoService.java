package com.oficina.api.service;

import com.oficina.api.dto.EnderecoRequest;
import com.oficina.api.dto.EnderecoResponse;
import com.oficina.api.entity.Endereco;
import com.oficina.api.exception.RecursoNaoEncontradoException;
import com.oficina.api.repository.EnderecoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EnderecoService {

    private final EnderecoRepository repo;

    @Transactional
    public EnderecoResponse cadastrar(EnderecoRequest req) {
        Endereco e = new Endereco();
        aplicarDados(e, req);
        return EnderecoResponse.from(repo.save(e));
    }

    @Transactional(readOnly = true)
    public List<EnderecoResponse> listar() {
        return repo.findAll().stream().map(EnderecoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public EnderecoResponse buscarPorId(Long id) {
        return EnderecoResponse.from(buscarEntidade(id));
    }

    @Transactional
    public EnderecoResponse atualizar(Long id, EnderecoRequest req) {
        Endereco e = buscarEntidade(id);
        aplicarDados(e, req);
        return EnderecoResponse.from(repo.save(e));
    }

    @Transactional
    public void excluir(Long id) {
        repo.delete(buscarEntidade(id));
    }

    private Endereco buscarEntidade(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Endereco", id));
    }

    private void aplicarDados(Endereco e, EnderecoRequest req) {
        e.setLogradouro(req.logradouro());
        e.setNumero(req.numero());
        e.setComplemento(req.complemento());
        e.setBairro(req.bairro());
        e.setCidade(req.cidade());
        e.setUf(req.uf().toUpperCase());
        e.setCep(req.cep());
    }
}
