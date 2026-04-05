package com.exemplo.ecommerce.service;

import com.exemplo.ecommerce.dto.cliente.ClienteRequest;
import com.exemplo.ecommerce.dto.cliente.ClienteResponse;
import com.exemplo.ecommerce.exception.RegraDeNegocioException;
import com.exemplo.ecommerce.exception.RecursoNaoEncontradoException;
import com.exemplo.ecommerce.mapper.ClienteMapper;
import com.exemplo.ecommerce.model.Cliente;
import com.exemplo.ecommerce.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;

    public ClienteService(ClienteRepository clienteRepository, ClienteMapper clienteMapper) {
        this.clienteRepository = clienteRepository;
        this.clienteMapper = clienteMapper;
    }

    @Transactional
    public ClienteResponse criar(ClienteRequest request) {
        validarEmailDuplicado(request.email(), null);
        Cliente cliente = clienteMapper.toEntity(request);
        return clienteMapper.toResponse(clienteRepository.save(cliente));
    }

    @Transactional(readOnly = true)
    public List<ClienteResponse> listar() {
        return clienteRepository.findAll()
                .stream()
                .map(clienteMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse buscarPorId(Long id) {
        return clienteMapper.toResponse(buscarEntidade(id));
    }

    @Transactional
    public ClienteResponse atualizar(Long id, ClienteRequest request) {
        Cliente cliente = buscarEntidade(id);
        validarEmailDuplicado(request.email(), id);
        clienteMapper.updateEntity(cliente, request);
        return clienteMapper.toResponse(clienteRepository.save(cliente));
    }

    @Transactional
    public void excluir(Long id) {
        Cliente cliente = buscarEntidade(id);

        if (!cliente.getPedidos().isEmpty()) {
            throw new RegraDeNegocioException("Não é possível excluir cliente com pedidos cadastrados");
        }

        clienteRepository.delete(cliente);
    }

    public Cliente buscarEntidade(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado"));
    }

    private void validarEmailDuplicado(String email, Long id) {
        boolean emailDuplicado = id == null
                ? clienteRepository.existsByEmail(email)
                : clienteRepository.existsByEmailAndIdNot(email, id);

        if (emailDuplicado) {
            throw new RegraDeNegocioException("Já existe cliente cadastrado com esse email");
        }
    }
}
