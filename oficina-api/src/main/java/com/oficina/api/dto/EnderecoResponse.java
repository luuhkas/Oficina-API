package com.oficina.api.dto;

import com.oficina.api.entity.Endereco;

public record EnderecoResponse(
        Long id,
        String logradouro,
        String numero,
        String complemento,
        String bairro,
        String cidade,
        String uf,
        String cep
) {
    public static EnderecoResponse from(Endereco e) {
        if (e == null) return null;
        return new EnderecoResponse(
                e.getId(),
                e.getLogradouro(),
                e.getNumero(),
                e.getComplemento(),
                e.getBairro(),
                e.getCidade(),
                e.getUf(),
                e.getCep()
        );
    }
}
