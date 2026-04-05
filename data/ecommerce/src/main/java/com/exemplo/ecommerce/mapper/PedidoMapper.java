package com.exemplo.ecommerce.mapper;

import com.exemplo.ecommerce.dto.pedido.ItemPedidoResponse;
import com.exemplo.ecommerce.dto.pedido.PedidoResponse;
import com.exemplo.ecommerce.model.ItemPedido;
import com.exemplo.ecommerce.model.Pedido;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class PedidoMapper {

    public PedidoResponse toResponse(Pedido pedido) {
        List<ItemPedidoResponse> itens = pedido.getItens()
                .stream()
                .map(this::toItemResponse)
                .toList();

        return new PedidoResponse(
                pedido.getId(),
                pedido.getData(),
                pedido.getStatus(),
                pedido.getTotal(),
                pedido.getCliente().getId(),
                pedido.getEndereco().getId(),
                itens
        );
    }

    private ItemPedidoResponse toItemResponse(ItemPedido item) {
        BigDecimal subtotal = item.getPrecoUnitario().multiply(BigDecimal.valueOf(item.getQuantidade()));

        return new ItemPedidoResponse(
                item.getId(),
                item.getProduto().getId(),
                item.getProduto().getNome(),
                item.getQuantidade(),
                item.getPrecoUnitario(),
                subtotal
        );
    }
}
