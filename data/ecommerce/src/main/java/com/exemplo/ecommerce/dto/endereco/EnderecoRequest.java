package com.exemplo.ecommerce.dto.endereco;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record EnderecoRequest(
        @NotBlank(message = "Rua é obrigatória")
        String rua,

        @NotBlank(message = "Cidade é obrigatória")
        String cidade,

        @NotBlank(message = "CEP é obrigatório")
        String cep,

        @NotNull(message = "clienteId é obrigatório")
        Long clienteId
) {
}
