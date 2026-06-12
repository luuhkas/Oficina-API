package com.oficina.api.dto;

import com.oficina.api.entity.Fornecedor;

public record FornecedorResponse(
        Long id,
        String razaoSocial,
        String cnpj,
        String telefone,
        String email,
        EnderecoResponse endereco
) {
    public static FornecedorResponse from(Fornecedor f) {
        if (f == null) return null;
        return new FornecedorResponse(
                f.getId(),
                f.getRazaoSocial(),
                f.getCnpj(),
                f.getTelefone(),
                f.getEmail(),
                EnderecoResponse.from(f.getEndereco())
        );
    }
}
