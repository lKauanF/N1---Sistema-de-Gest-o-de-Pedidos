package com.exemplo.ecommerce.mapper;

import com.exemplo.ecommerce.dto.endereco.EnderecoRequest;
import com.exemplo.ecommerce.dto.endereco.EnderecoResponse;
import com.exemplo.ecommerce.model.Endereco;
import org.springframework.stereotype.Component;

@Component
public class EnderecoMapper {

    public Endereco toEntity(EnderecoRequest request) {
        Endereco endereco = new Endereco();
        endereco.setRua(request.rua());
        endereco.setCidade(request.cidade());
        endereco.setCep(request.cep());
        return endereco;
    }

    public void updateEntity(Endereco endereco, EnderecoRequest request) {
        endereco.setRua(request.rua());
        endereco.setCidade(request.cidade());
        endereco.setCep(request.cep());
    }

    public EnderecoResponse toResponse(Endereco endereco) {
        return new EnderecoResponse(
                endereco.getId(),
                endereco.getRua(),
                endereco.getCidade(),
                endereco.getCep(),
                endereco.getCliente().getId()
        );
    }
}
