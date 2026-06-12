package com.oficina.api.repository;

import com.oficina.api.entity.OrdemServico;
import com.oficina.api.enums.StatusOS;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrdemServicoRepository extends JpaRepository<OrdemServico, Long> {

    Optional<OrdemServico> findByNumero(String numero);

    boolean existsByNumero(String numero);

    List<OrdemServico> findByStatus(StatusOS status);

    List<OrdemServico> findByClienteId(Long clienteId);

    List<OrdemServico> findByVeiculoId(Long veiculoId);

    List<OrdemServico> findByMecanicoResponsavelId(Long mecanicoId);

    List<OrdemServico> findByAbertaEmBetween(LocalDateTime inicio, LocalDateTime fim);
}
