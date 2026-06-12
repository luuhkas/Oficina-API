package com.oficina.api.repository;

import com.oficina.api.entity.Peca;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PecaRepository extends JpaRepository<Peca, Long> {

    Optional<Peca> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    List<Peca> findByNomeContainingIgnoreCase(String nome);

    List<Peca> findByCategoriaId(Long categoriaId);

    List<Peca> findByFornecedorId(Long fornecedorId);
}
