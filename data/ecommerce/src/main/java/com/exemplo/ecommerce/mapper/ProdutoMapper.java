package com.exemplo.ecommerce.mapper;

import com.exemplo.ecommerce.dto.produto.ProdutoRequest;
import com.exemplo.ecommerce.dto.produto.ProdutoResponse;
import com.exemplo.ecommerce.model.Produto;
import org.springframework.stereotype.Component;

@Component
public class ProdutoMapper {

    public Produto toEntity(ProdutoRequest request) {
        Produto produto = new Produto();
        produto.setNome(request.nome());
        produto.setPreco(request.preco());
        produto.setEstoque(request.estoque());
        return produto;
    }

    public void updateEntity(Produto produto, ProdutoRequest request) {
        produto.setNome(request.nome());
        produto.setPreco(request.preco());
        produto.setEstoque(request.estoque());
    }

    public ProdutoResponse toResponse(Produto produto) {
        return new ProdutoResponse(
                produto.getId(),
                produto.getNome(),
                produto.getPreco(),
                produto.getEstoque()
        );
    }
}
