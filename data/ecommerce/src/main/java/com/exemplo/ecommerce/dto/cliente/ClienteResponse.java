package com.exemplo.ecommerce.dto.cliente;

public record ClienteResponse(
        Long id,
        String nome,
        String email
) {
}
