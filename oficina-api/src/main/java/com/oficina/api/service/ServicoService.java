package com.oficina.api.service;

import com.oficina.api.dto.ServicoRequest;
import com.oficina.api.dto.ServicoResponse;
import com.oficina.api.entity.Servico;
import com.oficina.api.exception.RecursoNaoEncontradoException;
import com.oficina.api.repository.CategoriaRepository;
import com.oficina.api.repository.ServicoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServicoService {

    private final ServicoRepository repo;
    private final CategoriaRepository categoriaRepo;

    @Transactional
    public ServicoResponse cadastrar(ServicoRequest req) {
        Servico s = new Servico();
        aplicarDados(s, req);
        return ServicoResponse.from(repo.save(s));
    }

    @Transactional(readOnly = true)
    public List<ServicoResponse> listar() {
        return repo.findAll().stream().map(ServicoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ServicoResponse buscarPorId(Long id) {
        return ServicoResponse.from(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public List<ServicoResponse> buscarPorNome(String nome) {
        return repo.findByNomeContainingIgnoreCase(nome).stream().map(ServicoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ServicoResponse> buscarPorCategoria(Long categoriaId) {
        if (!categoriaRepo.existsById(categoriaId)) {
            throw new RecursoNaoEncontradoException("Categoria", categoriaId);
        }
        return repo.findByCategoriaId(categoriaId).stream().map(ServicoResponse::from).toList();
    }

    @Transactional
    public ServicoResponse atualizar(Long id, ServicoRequest req) {
        Servico s = buscarEntidade(id);
        aplicarDados(s, req);
        return ServicoResponse.from(repo.save(s));
    }

    @Transactional
    public void excluir(Long id) {
        repo.delete(buscarEntidade(id));
    }

    private Servico buscarEntidade(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Servico", id));
    }

    private void aplicarDados(Servico s, ServicoRequest req) {
        s.setNome(req.nome());
        s.setDescricao(req.descricao());
        s.setPrecoBase(req.precoBase());
        s.setDuracaoEstimadaMin(req.duracaoEstimadaMin());
        s.setCategoria(categoriaRepo.findById(req.categoriaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria", req.categoriaId())));
    }
}
