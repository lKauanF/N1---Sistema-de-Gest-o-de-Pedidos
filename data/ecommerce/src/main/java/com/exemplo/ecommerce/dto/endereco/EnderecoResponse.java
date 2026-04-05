package com.exemplo.ecommerce.dto.endereco;

public record EnderecoResponse(
        Long id,
        String rua,
        String cidade,
        String cep,
        Long clienteId
) {
}
