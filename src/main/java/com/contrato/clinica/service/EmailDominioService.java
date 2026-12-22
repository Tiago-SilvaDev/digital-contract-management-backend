package com.contrato.clinica.service;

import java.util.Hashtable;

import javax.naming.NameNotFoundException;
import javax.naming.NamingException;
import javax.naming.directory.Attributes;
import javax.naming.directory.DirContext;
import javax.naming.directory.InitialDirContext;

import org.springframework.stereotype.Service;

@Service
public class EmailDominioService {

    // VERIFICA SE O DOMÍNIO DO E-MAIL EXISTE (REGISTRO MX, A OU AAAA)
    // Não confirma que a caixa postal existe: isso só um código enviado
    // ao e-mail consegue provar. Pega domínios inexistentes e erros de
    // digitação como "gmial.com".
    public boolean dominioExiste(String email) {

        if (email == null) {
            return false;
        }

        String texto = email.trim();

        int arroba = texto.lastIndexOf('@');

        if (arroba < 1 || arroba == texto.length() - 1) {
            return false;
        }

        String dominio = texto.substring(arroba + 1).toLowerCase();

        Hashtable<String, String> ambiente = new Hashtable<>();

        ambiente.put(
                "java.naming.factory.initial",
                "com.sun.jndi.dns.DnsContextFactory"
        );
        ambiente.put("com.sun.jndi.dns.timeout.initial", "3000");
        ambiente.put("com.sun.jndi.dns.timeout.retries", "1");

        DirContext contexto = null;

        try {

            contexto = new InitialDirContext(ambiente);

            return possuiRegistros(contexto, dominio);

        } catch (NameNotFoundException e) {

            // Antes de recusar, confirma que o DNS do servidor funciona
            // consultando um domínio que certamente existe. Se ele também
            // "não existir", o DNS está com problema e o paciente não é
            // bloqueado.
            try {

                possuiRegistros(contexto, "google.com");

                return false;

            } catch (NamingException teste) {

                System.out.println(
                        "DNS não confiável neste servidor; "
                                + "verificação de e-mail ignorada."
                );

                return true;
            }

        } catch (NamingException e) {

            // Falha na consulta (rede, tempo esgotado): não bloqueia o paciente
            System.out.println(
                    "Não foi possível consultar o DNS de " + dominio
                            + ": " + e.getMessage()
            );

            return true;

        } finally {

            if (contexto != null) {

                try {
                    contexto.close();
                } catch (NamingException ignorado) {
                    // sem ação
                }
            }
        }
    }

    private boolean possuiRegistros(DirContext contexto, String dominio)
            throws NamingException {

        Attributes atributos = contexto.getAttributes(
                dominio,
                new String[] {"MX", "A", "AAAA"}
        );

        return atributos.get("MX") != null
                || atributos.get("A") != null
                || atributos.get("AAAA") != null;
    }
}