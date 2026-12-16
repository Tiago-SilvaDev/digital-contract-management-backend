package com.contrato.clinica.config;

import com.contrato.clinica.repository.AdministradorRepository;
import com.contrato.clinica.service.AdministradorService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AdministradorInicializador {

    @Bean
    public CommandLineRunner criarAdministradorInicial(
            AdministradorService administradorService,
            AdministradorRepository administradorRepository,
            @Value("${ADMIN_NOME}") String nome,
            @Value("${ADMIN_EMAIL}") String email,
            @Value("${ADMIN_SENHA}") String senha) {
        
                System.out.println("INICIALIZADOR DE ADMINISTRADOR CARREGADO!");
        return args -> {

            if (administradorRepository.findByEmail(email).isEmpty()) {

                administradorService.criarAdministrador(
                        nome,
                        email,
                        senha
                );

                System.out.println("ADMINISTRADOR INICIAL CRIADO!");

            } else {

                System.out.println("ADMINISTRADOR JÁ EXISTE.");
            }
        };
    }
}