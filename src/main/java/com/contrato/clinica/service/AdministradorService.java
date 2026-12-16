package com.contrato.clinica.service;

import com.contrato.clinica.model.Administrador;
import com.contrato.clinica.repository.AdministradorRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdministradorService {

    private final AdministradorRepository repository;
    private final PasswordEncoder passwordEncoder;

    public AdministradorService(
            AdministradorRepository repository,
            PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public void criarAdministrador(String nome, String email, String senha) {

        if (repository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("E-mail já cadastrado.");
        }

        Administrador administrador = new Administrador();
        administrador.setNome(nome);
        administrador.setEmail(email);
        administrador.setSenha(passwordEncoder.encode(senha));
        administrador.setAtivo(true);

        repository.save(administrador);
    }
}