package com.oficina.api.repository;

import com.oficina.api.entity.Mecanico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MecanicoRepository extends JpaRepository<Mecanico, Long> {

    Optional<Mecanico> findByCpf(String cpf);

    Optional<Mecanico> findByUsuarioId(Long usuarioId);

    List<Mecanico> findByAtivoTrue();

    List<Mecanico> findByEspecialidadeContainingIgnoreCase(String especialidade);
}
