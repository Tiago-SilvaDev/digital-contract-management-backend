package com.contrato.clinica.service;

import jakarta.persistence.EntityManager;

import java.util.List;

import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@EnableScheduling
public class SincronizacaoAutomaticaService {

    private final EntityManager entityManager;
    private final ContratoService contratoService;

    public SincronizacaoAutomaticaService(
            EntityManager entityManager,
            ContratoService contratoService) {

        this.entityManager = entityManager;
        this.contratoService = contratoService;
    }

    // Começa 1 minuto após o sistema subir e repete a cada 2 minutos.
    @Scheduled(initialDelay = 60000, fixedDelay = 120000)
    public void sincronizarPendentes() {

        List<Number> ids = entityManager.createQuery("""
                select c.id from Contrato c
                where c.statusAssinatura in ('AGUARDANDO_ASSINATURA', 'DOCUMENTO_CRIADO')
                  and c.status <> 'CANCELADO'
                """, Number.class).getResultList();

        System.out.println(
                "SINCRONIZAÇÃO AUTOMÁTICA: " + ids.size() + " pendente(s)"
        );

        for (Number id : ids) {

            // Um erro em um contrato não impede os demais.
            try {
                contratoService.sincronizarAssinatura(id.longValue());
            } catch (RuntimeException e) {
                System.out.println(
                        "Falha ao sincronizar o contrato " + id
                                + ": " + e.getMessage()
                );
            }

            // Pausa para não sobrecarregar a API da Autentique.
            try {
                Thread.sleep(1500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}