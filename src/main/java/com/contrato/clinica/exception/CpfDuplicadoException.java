package com.contrato.clinica.exception;

public class CpfDuplicadoException extends RuntimeException {

    public CpfDuplicadoException(String mensagem) {
        super(mensagem);
    }
}