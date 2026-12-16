package com.contrato.clinica.dto;

import java.math.BigDecimal;

public record ContratoPublicoResponse(
        String nomeCliente,
        BigDecimal valor
) {
}