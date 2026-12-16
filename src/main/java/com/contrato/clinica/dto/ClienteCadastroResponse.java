
package com.contrato.clinica.dto;

public record ClienteCadastroResponse(
        Integer id,
        String nome,
        String email,
        String mensagem
) {
}
