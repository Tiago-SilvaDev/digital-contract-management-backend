package com.contrato.clinica.dto;

public record ClienteAdminResponse(
        String nome,
        String cpf,
        String rg,
        String telefone,
        String email,
        String cep,
        String estado,
        String cidade,
        String bairro,
        String logradouro,
        String numero,
        String complemento
) {}