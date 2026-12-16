package com.contrato.clinica.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ContratoAdminResumoResponse(
        Integer id,
        String nomeCliente,
        String telefoneCliente,
        BigDecimal valor,
        String status,
        String statusAssinatura,
        LocalDateTime dataCriacao
) {}