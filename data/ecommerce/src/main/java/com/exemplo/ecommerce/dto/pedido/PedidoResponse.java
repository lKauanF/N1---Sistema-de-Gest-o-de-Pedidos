package com.exemplo.ecommerce.dto.pedido;

import com.exemplo.ecommerce.model.StatusPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(
        Long id,
        LocalDateTime data,
        StatusPedido status,
        BigDecimal total,
        Long clienteId,
        Long enderecoId,
        List<ItemPedidoResponse> itens
) {
}
