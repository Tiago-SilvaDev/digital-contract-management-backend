
package com.contrato.clinica.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CriarContratoRequest(

        @NotBlank(message = "O nome do cliente é obrigatório.")
        @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
        String nomeCliente,

        @NotBlank(message = "O telefone do cliente é obrigatório.")
        @Size(max = 20, message = "O telefone deve ter no máximo 20 caracteres.")
        @Pattern(
                regexp = "^[0-9()\\s+.-]+$",
                message = "O telefone contém caracteres inválidos."
        )
        String telefoneCliente,

        @NotNull(message = "O valor do tratamento é obrigatório.")
        @DecimalMin(value = "0.01", message = "O valor deve ser maior que zero.")
        BigDecimal valor

) {
}
