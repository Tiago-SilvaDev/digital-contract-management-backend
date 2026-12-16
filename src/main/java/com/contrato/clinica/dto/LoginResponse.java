package com.contrato.clinica.dto;

public record LoginResponse(
        String token,
        String nome,
        String email
) {
}