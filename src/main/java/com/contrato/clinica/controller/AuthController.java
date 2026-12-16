package com.contrato.clinica.controller;

import com.contrato.clinica.dto.LoginRequest;
import com.contrato.clinica.dto.LoginResponse;
import com.contrato.clinica.model.Administrador;
import com.contrato.clinica.repository.AdministradorRepository;
import com.contrato.clinica.service.JwtService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {
    "http://localhost:4200",
    "https://digital-contract-management-fronten-neon.vercel.app"
})
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final AdministradorRepository administradorRepository;
    private final JwtService jwtService;

    public AuthController(
            AuthenticationManager authenticationManager,
            AdministradorRepository administradorRepository,
            JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.administradorRepository = administradorRepository;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.senha()
                )
        );

        Administrador administrador = administradorRepository
                .findByEmail(request.email())
                .orElseThrow();

        String token = jwtService.gerarToken(administrador.getEmail());

        return ResponseEntity.ok(
                new LoginResponse(
                        token,
                        administrador.getNome(),
                        administrador.getEmail()
                )
        );
    }
}