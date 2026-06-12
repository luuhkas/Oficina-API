package com.oficina.api.repository;

import com.oficina.api.entity.Fornecedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FornecedorRepository extends JpaRepository<Fornecedor, Long> {

    Optional<Fornecedor> findByCnpj(String cnpj);

    boolean existsByCnpj(String cnpj);

    List<Fornecedor> findByRazaoSocialContainingIgnoreCase(String razaoSocial);
}
