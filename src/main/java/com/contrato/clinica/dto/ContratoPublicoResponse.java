package com.contrato.clinica.dto;

import java.math.BigDecimal;
import java.util.Map;

public record ContratoPublicoResponse(
        String nomeCliente,
        BigDecimal valor,
        String status,
        ClienteAdminResponse cliente,
        Map<String, Object> historicoSaude,
        String autorizacaoImagem,
        boolean pdfGerado,
        String linkAssinatura) {
}