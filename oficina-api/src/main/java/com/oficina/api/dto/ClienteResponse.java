package com.oficina.api.dto;

import com.oficina.api.entity.Cliente;

import java.time.LocalDateTime;

public record ClienteResponse(
        Long id,
        String nome,
        String cpfCnpj,
        String telefone,
        String email,
        EnderecoResponse endereco,
        LocalDateTime criadoEm
) {
    public static ClienteResponse from(Cliente c) {
        if (c == null) return null;
        return new ClienteResponse(
                c.getId(),
                c.getNome(),
                c.getCpfCnpj(),
                c.getTelefone(),
                c.getEmail(),
                EnderecoResponse.from(c.getEndereco()),
                c.getCriadoEm()
        );
    }
}
