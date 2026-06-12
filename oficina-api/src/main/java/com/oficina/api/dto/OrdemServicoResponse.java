package com.oficina.api.dto;

import com.oficina.api.entity.OrdemServico;
import com.oficina.api.enums.StatusOS;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrdemServicoResponse(
        Long id,
        String numero,
        Long veiculoId,
        String veiculoPlaca,
        Long clienteId,
        String clienteNome,
        Long mecanicoResponsavelId,
        String mecanicoResponsavelNome,
        StatusOS status,
        LocalDateTime abertaEm,
        LocalDateTime fechadaEm,
        String observacao,
        BigDecimal valorTotal,
        List<ItemOSResponse> itens,
        List<PagamentoResponse> pagamentos
) {
    public static OrdemServicoResponse from(OrdemServico os) {
        if (os == null) return null;
        return new OrdemServicoResponse(
                os.getId(),
                os.getNumero(),
                os.getVeiculo() != null ? os.getVeiculo().getId() : null,
                os.getVeiculo() != null ? os.getVeiculo().getPlaca() : null,
                os.getCliente() != null ? os.getCliente().getId() : null,
                os.getCliente() != null ? os.getCliente().getNome() : null,
                os.getMecanicoResponsavel() != null ? os.getMecanicoResponsavel().getId() : null,
                os.getMecanicoResponsavel() != null ? os.getMecanicoResponsavel().getNome() : null,
                os.getStatus(),
                os.getAbertaEm(),
                os.getFechadaEm(),
                os.getObservacao(),
                os.getValorTotal(),
                os.getItens().stream().map(ItemOSResponse::from).toList(),
                os.getPagamentos().stream().map(PagamentoResponse::from).toList()
        );
    }
}
