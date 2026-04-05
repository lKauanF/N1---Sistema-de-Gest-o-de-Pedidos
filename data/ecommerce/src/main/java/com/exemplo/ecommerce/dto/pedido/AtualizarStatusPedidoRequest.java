package com.exemplo.ecommerce.dto.pedido;

import com.exemplo.ecommerce.model.StatusPedido;
import jakarta.validation.constraints.NotNull;

public record AtualizarStatusPedidoRequest(
        @NotNull(message = "Status é obrigatório")
        StatusPedido status
) {
}
