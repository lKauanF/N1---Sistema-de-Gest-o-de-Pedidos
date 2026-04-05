package com.exemplo.ecommerce.mapper;

import com.exemplo.ecommerce.dto.cliente.ClienteRequest;
import com.exemplo.ecommerce.dto.cliente.ClienteResponse;
import com.exemplo.ecommerce.model.Cliente;
import org.springframework.stereotype.Component;

@Component
public class ClienteMapper {

    public Cliente toEntity(ClienteRequest request) {
        Cliente cliente = new Cliente();
        cliente.setNome(request.nome());
        cliente.setEmail(request.email());
        return cliente;
    }

    public void updateEntity(Cliente cliente, ClienteRequest request) {
        cliente.setNome(request.nome());
        cliente.setEmail(request.email());
    }

    public ClienteResponse toResponse(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getNome(),
                cliente.getEmail()
        );
    }
}
