package com.contrato.clinica.dto;

public record LoginRequest(
        String email,
        String senha
) {
}