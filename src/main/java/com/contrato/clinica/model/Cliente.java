package com.contrato.clinica.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "cliente")
@NoArgsConstructor
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // Nome
    @NotBlank(message = "O nome é obrigatório.")
    @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres.")
    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    // CPF
    @NotBlank(message = "O CPF é obrigatório.")
    @Pattern(
        regexp = "\\d{11}",
        message = "O CPF deve conter exatamente 11 números."
    )
    @Column(name = "cpf", nullable = false, unique = true, length = 11)
    private String cpf;

    // RG
    @Size(max = 20, message = "O RG deve ter no máximo 20 caracteres.")
    @Column(name = "rg", length = 20)
    private String rg;

    // Telefone
    @NotBlank(message = "O telefone é obrigatório.")
    @Pattern(
        regexp = "\\d{10,11}",
        message = "O telefone deve conter DDD e número, com 10 ou 11 dígitos."
    )
    @Column(name = "telefone", nullable = false, length = 20)
    private String telefone;

    // E-mail
    @Email(message = "Informe um endereço de e-mail válido.")
    @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres.")
    @Column(name = "email", length = 150)
    private String email;

    // CEP
    @Pattern(
        regexp = "^$|\\d{8}",
        message = "O CEP deve conter exatamente 8 números."
    )
    @Column(name = "cep", length = 8)
    private String cep;

    // Estado
    @Pattern(
        regexp = "^$|[A-Za-z]{2}",
        message = "O estado deve conter a sigla com 2 letras."
    )
    @Column(name = "estado", length = 2)
    private String estado;

    // Cidade
    @Size(max = 100, message = "A cidade deve ter no máximo 100 caracteres.")
    @Column(name = "cidade", length = 100)
    private String cidade;

    // Bairro
    @Size(max = 100, message = "O bairro deve ter no máximo 100 caracteres.")
    @Column(name = "bairro", length = 100)
    private String bairro;

    // Logradouro
    @Size(max = 150, message = "O logradouro deve ter no máximo 150 caracteres.")
    @Column(name = "logradouro", length = 150)
    private String logradouro;

    // Número
    @Size(max = 20, message = "O número deve ter no máximo 20 caracteres.")
    @Column(name = "numero", length = 20)
    private String numero;

    // Complemento
    @Size(max = 100, message = "O complemento deve ter no máximo 100 caracteres.")
    @Column(name = "complemento", length = 100)
    private String complemento;

    // Data de criação
    @Column(name = "criado_em", insertable = false, updatable = false)
    private LocalDateTime criadoEm;
}