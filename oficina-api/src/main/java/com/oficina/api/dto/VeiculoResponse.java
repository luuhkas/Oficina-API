package com.oficina.api.dto;

import com.oficina.api.entity.Veiculo;

public record VeiculoResponse(
        Long id,
        String placa,
        String marca,
        String modelo,
        Integer ano,
        String cor,
        Integer km,
        Long clienteId,
        String clienteNome
) {
    public static VeiculoResponse from(Veiculo v) {
        if (v == null) return null;
        return new VeiculoResponse(
                v.getId(),
                v.getPlaca(),
                v.getMarca(),
                v.getModelo(),
                v.getAno(),
                v.getCor(),
                v.getKm(),
                v.getCliente() != null ? v.getCliente().getId() : null,
                v.getCliente() != null ? v.getCliente().getNome() : null
        );
    }
}
