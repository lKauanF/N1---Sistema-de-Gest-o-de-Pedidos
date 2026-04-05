package com.exemplo.ecommerce.dto.pedido;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PedidoRequest(
        @NotNull(message = "clienteId é obrigatório")
        Long clienteId,

        @NotNull(message = "enderecoId é obrigatório")
        Long enderecoId,

        @Valid
        @NotEmpty(message = "O pedido precisa ter ao menos um item")
        List<ItemPedidoRequest> itens
) {
}
