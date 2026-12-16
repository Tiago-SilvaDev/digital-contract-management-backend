package com.contrato.clinica.dto;

import com.contrato.clinica.model.Cliente;
import jakarta.validation.Valid;

public record FinalizarAtendimentoRequest(

        @Valid
        Cliente dadosCliente,

        HistoricoSaude historicoSaude,

        String autorizacaoImagem

) {

    public record HistoricoSaude(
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
            String outrasDoencas
    ) {
    }
}