package com.contrato.clinica.repository;

import com.contrato.clinica.model.Cliente;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Integer> {

    boolean existsByCpf(String cpf);
    Optional<Cliente> findFirstByCpf(String cpf);
}