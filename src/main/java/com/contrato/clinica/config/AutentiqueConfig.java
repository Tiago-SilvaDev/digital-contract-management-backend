package com.contrato.clinica.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class AutentiqueConfig {

    @Value("${autentique.api.token}")
    private String apiToken;

    @Bean
    public RestClient autentiqueRestClient() {

        // Validar o token
        if (apiToken == null || apiToken.isBlank()) {
            throw new IllegalStateException(
                    "O token da Autentique não foi configurado."
            );
        }

        // Configurar os tempos limite
        SimpleClientHttpRequestFactory requestFactory =
                new SimpleClientHttpRequestFactory();

        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(30));

        // Criar o cliente HTTP
        return RestClient.builder()
                .baseUrl("https://api.autentique.com.br/v2/graphql")
                .defaultHeader("Authorization", "Bearer " + apiToken)
                .requestFactory(requestFactory)
                .build();
    }
}