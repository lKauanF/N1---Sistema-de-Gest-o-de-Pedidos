package com.exemplo.ecommerce.dto.produto;

import java.math.BigDecimal;

public record ProdutoResponse(
        Long id,
        String nome,
        BigDecimal preco,
        Integer estoque
) {
}
