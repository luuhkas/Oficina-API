package com.oficina.api.service;

import com.oficina.api.dto.UsuarioRequest;
import com.oficina.api.dto.UsuarioResponse;
import com.oficina.api.entity.Usuario;
import com.oficina.api.exception.RecursoNaoEncontradoException;
import com.oficina.api.exception.RegraNegocioException;
import com.oficina.api.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    @Transactional
    public UsuarioResponse cadastrar(UsuarioRequest req) {
        if (repo.existsByEmail(req.email())) {
            throw new RegraNegocioException("Ja existe usuario com email " + req.email());
        }
        Usuario u = new Usuario();
        u.setNome(req.nome());
        u.setEmail(req.email());
        u.setSenhaHash(encoder.encode(req.senha()));
        u.setRole(req.role());
        u.setAtivo(req.ativo() != null ? req.ativo() : true);
        return UsuarioResponse.from(repo.save(u));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return repo.findAll().stream().map(UsuarioResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Long id) {
        return UsuarioResponse.from(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorEmail(String email) {
        return UsuarioResponse.from(repo.findByEmail(email)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario com email " + email + " nao encontrado")));
    }

    @Transactional
    public UsuarioResponse atualizar(Long id, UsuarioRequest req) {
        Usuario u = buscarEntidade(id);
        if (!u.getEmail().equals(req.email()) && repo.existsByEmail(req.email())) {
            throw new RegraNegocioException("Ja existe outro usuario com email " + req.email());
        }
        u.setNome(req.nome());
        u.setEmail(req.email());
        u.setSenhaHash(encoder.encode(req.senha()));
        u.setRole(req.role());
        if (req.ativo() != null) {
            u.setAtivo(req.ativo());
        }
        return UsuarioResponse.from(repo.save(u));
    }

    @Transactional
    public void excluir(Long id) {
        repo.delete(buscarEntidade(id));
    }

    private Usuario buscarEntidade(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario", id));
    }
}
