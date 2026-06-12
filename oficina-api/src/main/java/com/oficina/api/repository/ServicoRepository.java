package com.oficina.api.repository;

import com.oficina.api.entity.Servico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServicoRepository extends JpaRepository<Servico, Long> {

    List<Servico> findByNomeContainingIgnoreCase(String nome);

    List<Servico> findByCategoriaId(Long categoriaId);
}
