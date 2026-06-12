package com.oficina.api.service;

import com.oficina.api.dto.PecaRequest;
import com.oficina.api.dto.PecaResponse;
import com.oficina.api.entity.Peca;
import com.oficina.api.exception.RecursoNaoEncontradoException;
import com.oficina.api.exception.RegraNegocioException;
import com.oficina.api.repository.CategoriaRepository;
import com.oficina.api.repository.FornecedorRepository;
import com.oficina.api.repository.PecaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PecaService {

    private final PecaRepository repo;
    private final CategoriaRepository categoriaRepo;
    private final FornecedorRepository fornecedorRepo;

    @Transactional
    public PecaResponse cadastrar(PecaRequest req) {
        if (repo.existsByCodigo(req.codigo())) {
            throw new RegraNegocioException("Ja existe peca com codigo " + req.codigo());
        }
        Peca p = new Peca();
        aplicarDados(p, req);
        return PecaResponse.from(repo.save(p));
    }

    @Transactional(readOnly = true)
    public List<PecaResponse> listar() {
        return repo.findAll().stream().map(PecaResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public PecaResponse buscarPorId(Long id) {
        return PecaResponse.from(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public List<PecaResponse> buscarPorNome(String nome) {
        return repo.findByNomeContainingIgnoreCase(nome).stream().map(PecaResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<PecaResponse> buscarPorCategoria(Long categoriaId) {
        if (!categoriaRepo.existsById(categoriaId)) {
            throw new RecursoNaoEncontradoException("Categoria", categoriaId);
        }
        return repo.findByCategoriaId(categoriaId).stream().map(PecaResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<PecaResponse> buscarPorFornecedor(Long fornecedorId) {
        if (!fornecedorRepo.existsById(fornecedorId)) {
            throw new RecursoNaoEncontradoException("Fornecedor", fornecedorId);
        }
        return repo.findByFornecedorId(fornecedorId).stream().map(PecaResponse::from).toList();
    }

    @Transactional
    public PecaResponse atualizar(Long id, PecaRequest req) {
        Peca p = buscarEntidade(id);
        if (!p.getCodigo().equals(req.codigo()) && repo.existsByCodigo(req.codigo())) {
            throw new RegraNegocioException("Ja existe outra peca com codigo " + req.codigo());
        }
        aplicarDados(p, req);
        return PecaResponse.from(repo.save(p));
    }

    @Transactional
    public void excluir(Long id) {
        repo.delete(buscarEntidade(id));
    }

    private Peca buscarEntidade(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Peca", id));
    }

    private void aplicarDados(Peca p, PecaRequest req) {
        p.setNome(req.nome());
        p.setCodigo(req.codigo());
        p.setPrecoVenda(req.precoVenda());
        p.setEstoque(req.estoque());
        p.setCategoria(categoriaRepo.findById(req.categoriaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria", req.categoriaId())));
        p.setFornecedor(fornecedorRepo.findById(req.fornecedorId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Fornecedor", req.fornecedorId())));
    }
}
