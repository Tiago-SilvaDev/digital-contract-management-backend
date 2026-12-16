package com.contrato.clinica.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ContratoAdminDetalheResponse(

        Integer id,
        String nomeCliente,
        String telefoneCliente,
        BigDecimal valor,
        String status,
        String statusAssinatura,
        LocalDateTime dataCriacao,

        ClienteAdminResponse cliente,

        String tratamentoMedico,
        String medicamentos,
        String medicamentosQuais,
        String doenteOuHospitalizado,
        String convulsoes,
        String problemasSanguineos,
        String problemasAnestesia,
        String traumaFace,
        String gravida,
        String febreReumatica,
        String problemasCardiacos,
        String problemasRenais,
        String problemasGastricos,
        String problemasRespiratorios,
        String diabetes,
        String aids,
        String hipertensao,
        String outrasDoencas,

        String autorizacaoImagem

) {}