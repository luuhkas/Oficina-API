package com.oficina.api.service;

import com.oficina.api.dto.*;
import com.oficina.api.entity.*;
import com.oficina.api.enums.StatusOS;
import com.oficina.api.enums.TipoItem;
import com.oficina.api.exception.RecursoNaoEncontradoException;
import com.oficina.api.exception.RegraNegocioException;
import com.oficina.api.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrdemServicoService {

    private final OrdemServicoRepository repo;
    private final VeiculoRepository veiculoRepo;
    private final ClienteRepository clienteRepo;
    private final MecanicoRepository mecanicoRepo;
    private final PecaRepository pecaRepo;
    private final ServicoRepository servicoRepo;
    private final ItemOSRepository itemRepo;
    private final PagamentoRepository pagamentoRepo;

    // -------- CRUD da OS --------

    @Transactional
    public OrdemServicoResponse cadastrar(CriarOrdemServicoRequest req) {
        Veiculo v = veiculoRepo.findById(req.veiculoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Veiculo", req.veiculoId()));

        OrdemServico os = new OrdemServico();
        os.setVeiculo(v);
        os.setCliente(v.getCliente());
        os.setStatus(StatusOS.ABERTA);
        os.setAbertaEm(LocalDateTime.now());
        os.setObservacao(req.observacao());
        os.setValorTotal(BigDecimal.ZERO);

        if (req.mecanicoResponsavelId() != null) {
            Mecanico m = mecanicoRepo.findById(req.mecanicoResponsavelId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Mecanico", req.mecanicoResponsavelId()));
            os.setMecanicoResponsavel(m);
        }

        return OrdemServicoResponse.from(repo.save(os));
    }

    @Transactional(readOnly = true)
    public List<OrdemServicoResponse> listar() {
        return repo.findAll().stream().map(OrdemServicoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public OrdemServicoResponse buscarPorId(Long id) {
        return OrdemServicoResponse.from(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public OrdemServicoResponse buscarPorNumero(String numero) {
        return OrdemServicoResponse.from(repo.findByNumero(numero)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ordem de servico " + numero + " nao encontrada")));
    }

    @Transactional(readOnly = true)
    public List<OrdemServicoResponse> buscarPorStatus(StatusOS status) {
        return repo.findByStatus(status).stream().map(OrdemServicoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<OrdemServicoResponse> buscarPorCliente(Long clienteId) {
        if (!clienteRepo.existsById(clienteId)) {
            throw new RecursoNaoEncontradoException("Cliente", clienteId);
        }
        return repo.findByClienteId(clienteId).stream().map(OrdemServicoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<OrdemServicoResponse> buscarPorVeiculo(Long veiculoId) {
        if (!veiculoRepo.existsById(veiculoId)) {
            throw new RecursoNaoEncontradoException("Veiculo", veiculoId);
        }
        return repo.findByVeiculoId(veiculoId).stream().map(OrdemServicoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<OrdemServicoResponse> buscarPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null || inicio.isAfter(fim)) {
            throw new RegraNegocioException("Periodo invalido");
        }
        return repo.findByAbertaEmBetween(inicio, fim).stream().map(OrdemServicoResponse::from).toList();
    }

    @Transactional
    public OrdemServicoResponse atualizar(Long id, AtualizarOrdemServicoRequest req) {
        OrdemServico os = buscarEntidade(id);
        garantirNaoCancelada(os);
        if (req.mecanicoResponsavelId() != null) {
            Mecanico m = mecanicoRepo.findById(req.mecanicoResponsavelId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Mecanico", req.mecanicoResponsavelId()));
            os.setMecanicoResponsavel(m);
        } else {
            os.setMecanicoResponsavel(null);
        }
        os.setObservacao(req.observacao());
        return OrdemServicoResponse.from(repo.save(os));
    }

    @Transactional
    public OrdemServicoResponse mudarStatus(Long id, StatusOS novoStatus) {
        OrdemServico os = buscarEntidade(id);
        if (os.getStatus() == StatusOS.CANCELADA) {
            throw new RegraNegocioException("OS ja esta cancelada e nao pode mudar de status");
        }
        if (os.getStatus() == StatusOS.CONCLUIDA && novoStatus != StatusOS.CONCLUIDA) {
            throw new RegraNegocioException("OS ja esta concluida");
        }
        os.setStatus(novoStatus);
        if (novoStatus == StatusOS.CONCLUIDA || novoStatus == StatusOS.CANCELADA) {
            os.setFechadaEm(LocalDateTime.now());
        }
        return OrdemServicoResponse.from(repo.save(os));
    }

    @Transactional
    public void excluir(Long id) {
        repo.delete(buscarEntidade(id));
    }

    // -------- Sub-recurso: itens --------

    @Transactional
    public ItemOSResponse adicionarItem(Long osId, AdicionarItemOSRequest req) {
        OrdemServico os = buscarEntidade(osId);
        garantirNaoCancelada(os);
        if (os.getStatus() == StatusOS.CONCLUIDA) {
            throw new RegraNegocioException("OS ja concluida, nao aceita novos itens");
        }

        ItemOS item = new ItemOS();
        item.setOrdemServico(os);
        item.setTipo(req.tipo());
        item.setQuantidade(req.quantidade());

        BigDecimal unitario;
        if (req.tipo() == TipoItem.PECA) {
            if (req.pecaId() == null) {
                throw new RegraNegocioException("pecaId obrigatorio quando tipo=PECA");
            }
            Peca p = pecaRepo.findById(req.pecaId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Peca", req.pecaId()));
            item.setPeca(p);
            item.setServico(null);
            unitario = p.getPrecoVenda();
        } else {
            if (req.servicoId() == null) {
                throw new RegraNegocioException("servicoId obrigatorio quando tipo=SERVICO");
            }
            Servico s = servicoRepo.findById(req.servicoId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Servico", req.servicoId()));
            item.setServico(s);
            item.setPeca(null);
            unitario = s.getPrecoBase();
        }
        item.setValorUnitario(unitario);
        item.setValorTotal(unitario.multiply(BigDecimal.valueOf(req.quantidade())));

        ItemOS salvo = itemRepo.save(item);
        recalcularValorTotal(os);
        return ItemOSResponse.from(salvo);
    }

    @Transactional
    public void removerItem(Long osId, Long itemId) {
        OrdemServico os = buscarEntidade(osId);
        ItemOS item = itemRepo.findById(itemId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Item da OS", itemId));
        if (!item.getOrdemServico().getId().equals(os.getId())) {
            throw new RegraNegocioException("Item nao pertence a esta OS");
        }
        garantirNaoCancelada(os);
        itemRepo.delete(item);
        recalcularValorTotal(os);
    }

    @Transactional(readOnly = true)
    public List<ItemOSResponse> listarItens(Long osId) {
        if (!repo.existsById(osId)) {
            throw new RecursoNaoEncontradoException("Ordem de servico", osId);
        }
        return itemRepo.findByOrdemServicoId(osId).stream().map(ItemOSResponse::from).toList();
    }

    // -------- Sub-recurso: pagamentos --------

    @Transactional
    public PagamentoResponse registrarPagamento(Long osId, RegistrarPagamentoRequest req) {
        OrdemServico os = buscarEntidade(osId);
        garantirNaoCancelada(os);

        Pagamento p = new Pagamento();
        p.setOrdemServico(os);
        p.setForma(req.forma());
        p.setValor(req.valor());
        p.setPagoEm(req.pagoEm() != null ? req.pagoEm() : LocalDateTime.now());
        p.setObservacao(req.observacao());
        return PagamentoResponse.from(pagamentoRepo.save(p));
    }

    @Transactional
    public void removerPagamento(Long osId, Long pagamentoId) {
        OrdemServico os = buscarEntidade(osId);
        Pagamento p = pagamentoRepo.findById(pagamentoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pagamento", pagamentoId));
        if (!p.getOrdemServico().getId().equals(os.getId())) {
            throw new RegraNegocioException("Pagamento nao pertence a esta OS");
        }
        pagamentoRepo.delete(p);
    }

    @Transactional(readOnly = true)
    public List<PagamentoResponse> listarPagamentos(Long osId) {
        if (!repo.existsById(osId)) {
            throw new RecursoNaoEncontradoException("Ordem de servico", osId);
        }
        return pagamentoRepo.findByOrdemServicoId(osId).stream().map(PagamentoResponse::from).toList();
    }

    // -------- Helpers internos --------

    private OrdemServico buscarEntidade(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ordem de servico", id));
    }

    private void recalcularValorTotal(OrdemServico os) {
        BigDecimal total = itemRepo.findByOrdemServicoId(os.getId()).stream()
                .map(ItemOS::getValorTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        os.setValorTotal(total);
        repo.save(os);
    }

    private void garantirNaoCancelada(OrdemServico os) {
        if (os.getStatus() == StatusOS.CANCELADA) {
            throw new RegraNegocioException("OS esta cancelada");
        }
    }
}
