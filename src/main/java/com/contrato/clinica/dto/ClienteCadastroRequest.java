
package com.contrato.clinica.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClienteCadastroRequest(

        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
        String nome,

        @NotBlank(message = "O CPF é obrigatório.")
        @Pattern(
                regexp = "\\d{11}|\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}",
                message = "Informe um CPF válido no formato esperado."
        )
        String cpf,

        @Size(max = 20, message = "O RG deve ter no máximo 20 caracteres.")
        String rg,

        @NotBlank(message = "O telefone é obrigatório.")
        @Pattern(
                regexp = "\\d{10,11}",
                message = "O telefone deve conter DDD e número, com 10 ou 11 dígitos."
        )
        String telefone,

        @Email(message = "Informe um endereço de e-mail válido.")
        @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres.")
        String email,

        @Pattern(regexp = "^$|\\d{8}", message = "O CEP deve conter 8 números.")
        String cep,

        @Pattern(regexp = "^$|[A-Za-z]{2}", message = "Informe a sigla do estado com 2 letras.")
        String estado,

        @Size(max = 100)
        String cidade,

        @Size(max = 100)
        String bairro,

        @Size(max = 150)
        String logradouro,

        @Size(max = 20)
        String numero,

        @Size(max = 100)
        String complemento

) {
}