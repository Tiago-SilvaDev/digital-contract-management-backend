package com.contrato.clinica.repository;

import com.contrato.clinica.model.Contrato;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ContratoRepository extends JpaRepository<Contrato, Integer> {

    @Override
    @EntityGraph(attributePaths = "cliente")
    List<Contrato> findAll();

    @EntityGraph(attributePaths = "cliente")
    List<Contrato> findByClienteId(Integer clienteId);

    Optional<Contrato> findByToken(String token);

    @Override
    @EntityGraph(attributePaths = "cliente")
    Optional<Contrato> findById(Integer id);
}