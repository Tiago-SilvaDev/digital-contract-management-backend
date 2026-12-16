package com.contrato.clinica.service;

import org.springframework.stereotype.Service;

import com.contrato.clinica.exception.CpfDuplicadoException;
import com.contrato.clinica.model.Cliente;
import com.contrato.clinica.repository.ClienteRepository;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public Cliente cadastrarCliente(Cliente cliente) {

        if (clienteRepository.existsByCpf(cliente.getCpf())) {
            throw new CpfDuplicadoException(
                "Já existe um cliente cadastrado com esse CPF."
            );
        }

        return clienteRepository.save(cliente);
    }
}