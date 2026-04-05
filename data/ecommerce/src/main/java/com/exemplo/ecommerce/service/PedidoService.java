package com.exemplo.ecommerce.service;

import com.exemplo.ecommerce.dto.pedido.AtualizarStatusPedidoRequest;
import com.exemplo.ecommerce.dto.pedido.ItemPedidoRequest;
import com.exemplo.ecommerce.dto.pedido.PedidoRequest;
import com.exemplo.ecommerce.dto.pedido.PedidoResponse;
import com.exemplo.ecommerce.exception.RegraDeNegocioException;
import com.exemplo.ecommerce.exception.RecursoNaoEncontradoException;
import com.exemplo.ecommerce.mapper.PedidoMapper;
import com.exemplo.ecommerce.model.Cliente;
import com.exemplo.ecommerce.model.Endereco;
import com.exemplo.ecommerce.model.ItemPedido;
import com.exemplo.ecommerce.model.Pedido;
import com.exemplo.ecommerce.model.Produto;
import com.exemplo.ecommerce.model.StatusPedido;
import com.exemplo.ecommerce.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteService clienteService;
    private final EnderecoService enderecoService;
    private final ProdutoService produtoService;
    private final PedidoMapper pedidoMapper;

    public PedidoService(PedidoRepository pedidoRepository,
                         ClienteService clienteService,
                         EnderecoService enderecoService,
                         ProdutoService produtoService,
                         PedidoMapper pedidoMapper) {
        this.pedidoRepository = pedidoRepository;
        this.clienteService = clienteService;
        this.enderecoService = enderecoService;
        this.produtoService = produtoService;
        this.pedidoMapper = pedidoMapper;
    }

    @Transactional
    public PedidoResponse criar(PedidoRequest request) {
        Cliente cliente = clienteService.buscarEntidade(request.clienteId());
        Endereco endereco = enderecoService.buscarEntidade(request.enderecoId());

        validarEnderecoDoCliente(cliente, endereco);
        validarEnderecoDisponivel(endereco.getId());

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setEndereco(endereco);
        pedido.setData(LocalDateTime.now());
        pedido.setStatus(StatusPedido.CRIADO);

        List<ItemPedido> itens = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (ItemPedidoRequest itemRequest : request.itens()) {
            Produto produto = produtoService.buscarEntidade(itemRequest.produtoId());
            validarEstoque(produto, itemRequest.quantidade());

            produto.setEstoque(produto.getEstoque() - itemRequest.quantidade());

            ItemPedido item = new ItemPedido();
            item.setPedido(pedido);
            item.setProduto(produto);
            item.setQuantidade(itemRequest.quantidade());
            item.setPrecoUnitario(produto.getPreco());

            itens.add(item);

            BigDecimal subtotal = produto.getPreco().multiply(BigDecimal.valueOf(itemRequest.quantidade()));
            total = total.add(subtotal);
        }

        pedido.setItens(itens);
        pedido.setTotal(total);

        Pedido pedidoSalvo = pedidoRepository.save(pedido);
        return pedidoMapper.toResponse(pedidoSalvo);
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> listar(Long clienteId) {
        List<Pedido> pedidos = clienteId == null
                ? pedidoRepository.findAll()
                : pedidoRepository.findByClienteId(clienteId);

        return pedidos.stream()
                .map(pedidoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponse buscarPorId(Long id) {
        return pedidoMapper.toResponse(buscarEntidade(id));
    }

    @Transactional
    public PedidoResponse atualizarStatus(Long id, AtualizarStatusPedidoRequest request) {
        Pedido pedido = buscarEntidade(id);
        StatusPedido novoStatus = request.status();
        StatusPedido statusAtual = pedido.getStatus();

        if (statusAtual == StatusPedido.CANCELADO) {
            throw new RegraDeNegocioException("Pedido cancelado não pode ter status alterado");
        }

        if (!transicaoValida(statusAtual, novoStatus)) {
            throw new RegraDeNegocioException("Fluxo inválido de status. Fluxo permitido: CRIADO -> PAGO -> ENVIADO");
        }

        pedido.setStatus(novoStatus);
        return pedidoMapper.toResponse(pedidoRepository.save(pedido));
    }

    @Transactional
    public void cancelar(Long id) {
        Pedido pedido = buscarEntidade(id);

        if (pedido.getStatus() != StatusPedido.CRIADO) {
            throw new RegraDeNegocioException("Apenas pedidos com status CRIADO podem ser cancelados");
        }

        for (ItemPedido item : pedido.getItens()) {
            Produto produto = item.getProduto();
            produto.setEstoque(produto.getEstoque() + item.getQuantidade());
        }

        pedido.setStatus(StatusPedido.CANCELADO);
        pedidoRepository.save(pedido);
    }

    public Pedido buscarEntidade(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado"));
    }

    private void validarEstoque(Produto produto, Integer quantidade) {
        if (produto.getEstoque() < quantidade) {
            throw new RegraDeNegocioException(
                    "Estoque insuficiente para o produto: " + produto.getNome()
            );
        }
    }

    private void validarEnderecoDoCliente(Cliente cliente, Endereco endereco) {
        if (!endereco.getCliente().getId().equals(cliente.getId())) {
            throw new RegraDeNegocioException("O endereço informado não pertence ao cliente");
        }
    }

    private void validarEnderecoDisponivel(Long enderecoId) {
        if (pedidoRepository.existsByEnderecoId(enderecoId)) {
            throw new RegraDeNegocioException(
                    "Esse endereço já está vinculado a outro pedido, por causa do relacionamento 1:1 exigido no trabalho"
            );
        }
    }

    private boolean transicaoValida(StatusPedido atual, StatusPedido novo) {
        return (atual == StatusPedido.CRIADO && novo == StatusPedido.PAGO)
                || (atual == StatusPedido.PAGO && novo == StatusPedido.ENVIADO);
    }
}
