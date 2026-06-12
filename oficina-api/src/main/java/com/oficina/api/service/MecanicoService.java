package com.oficina.api.service;

import com.oficina.api.dto.MecanicoRequest;
import com.oficina.api.dto.MecanicoResponse;
import com.oficina.api.entity.Mecanico;
import com.oficina.api.entity.Usuario;
import com.oficina.api.exception.RecursoNaoEncontradoException;
import com.oficina.api.exception.RegraNegocioException;
import com.oficina.api.repository.MecanicoRepository;
import com.oficina.api.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MecanicoService {

    private final MecanicoRepository repo;
    private final UsuarioRepository usuarioRepo;

    @Transactional
    public MecanicoResponse cadastrar(MecanicoRequest req) {
        if (req.cpf() != null && !req.cpf().isBlank() && repo.findByCpf(req.cpf()).isPresent()) {
            throw new RegraNegocioException("Ja existe mecanico com CPF " + req.cpf());
        }
        Mecanico m = new Mecanico();
        aplicarDados(m, req);
        return MecanicoResponse.from(repo.save(m));
    }

    @Transactional(readOnly = true)
    public List<MecanicoResponse> listar() {
        return repo.findAll().stream().map(MecanicoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public MecanicoResponse buscarPorId(Long id) {
        return MecanicoResponse.from(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public List<MecanicoResponse> listarAtivos() {
        return repo.findByAtivoTrue().stream().map(MecanicoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<MecanicoResponse> buscarPorEspecialidade(String especialidade) {
        return repo.findByEspecialidadeContainingIgnoreCase(especialidade).stream()
                .map(MecanicoResponse::from).toList();
    }

    @Transactional
    public MecanicoResponse atualizar(Long id, MecanicoRequest req) {
        Mecanico m = buscarEntidade(id);
        if (req.cpf() != null && !req.cpf().isBlank()
                && !req.cpf().equals(m.getCpf())
                && repo.findByCpf(req.cpf()).isPresent()) {
            throw new RegraNegocioException("Ja existe outro mecanico com CPF " + req.cpf());
        }
        aplicarDados(m, req);
        return MecanicoResponse.from(repo.save(m));
    }

    @Transactional
    public void excluir(Long id) {
        repo.delete(buscarEntidade(id));
    }

    private Mecanico buscarEntidade(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Mecanico", id));
    }

    private void aplicarDados(Mecanico m, MecanicoRequest req) {
        m.setNome(req.nome());
        m.setCpf(req.cpf() != null && req.cpf().isBlank() ? null : req.cpf());
        m.setEspecialidade(req.especialidade());
        m.setAtivo(req.ativo() != null ? req.ativo() : true);
        m.setUsuario(buscarUsuario(req.usuarioId()));
    }

    private Usuario buscarUsuario(Long id) {
        if (id == null) return null;
        return usuarioRepo.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuario", id));
    }
}
