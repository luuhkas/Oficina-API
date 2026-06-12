package com.oficina.api.service;

import com.oficina.api.dto.CategoriaRequest;
import com.oficina.api.dto.CategoriaResponse;
import com.oficina.api.entity.Categoria;
import com.oficina.api.exception.RecursoNaoEncontradoException;
import com.oficina.api.exception.RegraNegocioException;
import com.oficina.api.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository repo;

    @Transactional
    public CategoriaResponse cadastrar(CategoriaRequest req) {
        if (repo.existsByNomeIgnoreCase(req.nome())) {
            throw new RegraNegocioException("Ja existe categoria com nome '" + req.nome() + "'");
        }
        Categoria c = new Categoria();
        c.setNome(req.nome());
        c.setDescricao(req.descricao());
        return CategoriaResponse.from(repo.save(c));
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listar() {
        return repo.findAll().stream().map(CategoriaResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CategoriaResponse buscarPorId(Long id) {
        return CategoriaResponse.from(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> buscarPorNome(String nome) {
        return repo.findByNomeContainingIgnoreCase(nome).stream().map(CategoriaResponse::from).toList();
    }

    @Transactional
    public CategoriaResponse atualizar(Long id, CategoriaRequest req) {
        Categoria c = buscarEntidade(id);
        if (!c.getNome().equalsIgnoreCase(req.nome()) && repo.existsByNomeIgnoreCase(req.nome())) {
            throw new RegraNegocioException("Ja existe outra categoria com nome '" + req.nome() + "'");
        }
        c.setNome(req.nome());
        c.setDescricao(req.descricao());
        return CategoriaResponse.from(repo.save(c));
    }

    @Transactional
    public void excluir(Long id) {
        repo.delete(buscarEntidade(id));
    }

    private Categoria buscarEntidade(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria", id));
    }
}
