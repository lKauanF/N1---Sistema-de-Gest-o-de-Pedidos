package com.exemplo.ecommerce.service;

import com.exemplo.ecommerce.dto.endereco.EnderecoRequest;
import com.exemplo.ecommerce.dto.endereco.EnderecoResponse;
import com.exemplo.ecommerce.exception.RegraDeNegocioException;
import com.exemplo.ecommerce.exception.RecursoNaoEncontradoException;
import com.exemplo.ecommerce.mapper.EnderecoMapper;
import com.exemplo.ecommerce.model.Cliente;
import com.exemplo.ecommerce.model.Endereco;
import com.exemplo.ecommerce.repository.EnderecoRepository;
import com.exemplo.ecommerce.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EnderecoService {

    private final EnderecoRepository enderecoRepository;
    private final PedidoRepository pedidoRepository;
    private final ClienteService clienteService;
    private final EnderecoMapper enderecoMapper;

    public EnderecoService(EnderecoRepository enderecoRepository,
                           PedidoRepository pedidoRepository,
                           ClienteService clienteService,
                           EnderecoMapper enderecoMapper) {
        this.enderecoRepository = enderecoRepository;
        this.pedidoRepository = pedidoRepository;
        this.clienteService = clienteService;
        this.enderecoMapper = enderecoMapper;
    }

    @Transactional
    public EnderecoResponse criar(EnderecoRequest request) {
        Cliente cliente = clienteService.buscarEntidade(request.clienteId());
        Endereco endereco = enderecoMapper.toEntity(request);
        endereco.setCliente(cliente);
        return enderecoMapper.toResponse(enderecoRepository.save(endereco));
    }

    @Transactional(readOnly = true)
    public List<EnderecoResponse> listar(Long clienteId) {
        List<Endereco> enderecos = clienteId == null
                ? enderecoRepository.findAll()
                : enderecoRepository.findByClienteId(clienteId);

        return enderecos.stream()
                .map(enderecoMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EnderecoResponse buscarPorId(Long id) {
        return enderecoMapper.toResponse(buscarEntidade(id));
    }

    @Transactional
    public EnderecoResponse atualizar(Long id, EnderecoRequest request) {
        Endereco endereco = buscarEntidade(id);
        Cliente cliente = clienteService.buscarEntidade(request.clienteId());
        enderecoMapper.updateEntity(endereco, request);
        endereco.setCliente(cliente);
        return enderecoMapper.toResponse(enderecoRepository.save(endereco));
    }

    @Transactional
    public void excluir(Long id) {
        Endereco endereco = buscarEntidade(id);

        if (pedidoRepository.existsByEnderecoId(id)) {
            throw new RegraDeNegocioException("Não é possível excluir endereço que já está vinculado a um pedido");
        }

        enderecoRepository.delete(endereco);
    }

    public Endereco buscarEntidade(Long id) {
        return enderecoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Endereço não encontrado"));
    }
}
