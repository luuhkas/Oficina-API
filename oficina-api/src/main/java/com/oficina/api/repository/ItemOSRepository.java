package com.oficina.api.repository;

import com.oficina.api.entity.ItemOS;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemOSRepository extends JpaRepository<ItemOS, Long> {

    List<ItemOS> findByOrdemServicoId(Long ordemServicoId);
}
