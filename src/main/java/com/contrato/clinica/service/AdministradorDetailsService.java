package com.contrato.clinica.service;

import com.contrato.clinica.model.Administrador;
import com.contrato.clinica.repository.AdministradorRepository;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AdministradorDetailsService implements UserDetailsService {

    private final AdministradorRepository administradorRepository;

    public AdministradorDetailsService(AdministradorRepository administradorRepository) {
        this.administradorRepository = administradorRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) {

        Administrador administrador = administradorRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Administrador não encontrado."
                ));

        return User.builder()
                .username(administrador.getEmail())
                .password(administrador.getSenha())
                .roles("ADMIN")
                .disabled(!administrador.getAtivo())
                .build();
    }
}