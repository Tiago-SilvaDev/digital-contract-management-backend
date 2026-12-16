
package com.contrato.clinica.service;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AutentiqueServiceTest {

    @Autowired
    private AutentiqueService autentiqueService;

    @Test
    void deveBuscarUsuarioAtualNaAutentique() {

        Map<String, Object> resposta =
                autentiqueService.buscarUsuarioAtual();

        assertNotNull(resposta);

        assertTrue(
                resposta.containsKey("data"),
                "Resposta recebida: " + resposta
        );

        System.out.println(
                "Conexão com a Autentique realizada com sucesso!"
        );
    }
}
