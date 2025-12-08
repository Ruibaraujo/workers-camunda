package com.amplificadores.production.messages;

import io.camunda.zeebe.client.ZeebeClient;
import io.camunda.zeebe.client.impl.oauth.OAuthCredentialsProvider;
import io.camunda.zeebe.client.impl.oauth.OAuthCredentialsProviderBuilder;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class PublicarMensagemArmazem {
    // Mesmas configurações do Camunda Cloud
    private static final String ZEEBE_ADDRESS = "dfdb8d36-5bf6-4b20-be42-8205ce0805f0.bru-2.zeebe.camunda.io:443";
    private static final String ZEEBE_CLIENT_ID = "xXRYsnLq6WXSNEAGZcnv8Unw_dO3EyDl";
    private static final String ZEEBE_CLIENT_SECRET = "XYRc4jYEf2Aqb9FhiG1uDOrmlJMdzwvhIP9TsQyeQVC3aI~PeDX3EE_mhbQkbdz7";
    private static final String ZEEBE_AUTHORIZATION_SERVER_URL = "https://login.cloud.camunda.io/oauth/token";
    private static final String ZEEBE_TOKEN_AUDIENCE = "zeebe.camunda.io";

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("SIMULADOR DE REPOSIÇÃO DE STOCK - ARMAZÉM");
        System.out.println("========================================\n");

        Scanner scanner = new Scanner(System.in);

        // Solicitar número de série
        System.out.print("Número de Série do amplificador (ex: AMP-1234-1234): ");
        String numeroSerie = scanner.nextLine().trim();

        if (numeroSerie.isEmpty()) {
            System.err.println("Erro: Número de série não pode estar vazio!");
            return;
        }

        System.out.println("\nConectando ao Camunda Cloud...");

        // Configurar credenciais OAuth
        final OAuthCredentialsProvider credentialsProvider =
                new OAuthCredentialsProviderBuilder()
                        .authorizationServerUrl(ZEEBE_AUTHORIZATION_SERVER_URL)
                        .audience(ZEEBE_TOKEN_AUDIENCE)
                        .clientId(ZEEBE_CLIENT_ID)
                        .clientSecret(ZEEBE_CLIENT_SECRET)
                        .build();

        try {
            // Criar cliente Zeebe
            final ZeebeClient client =
                    ZeebeClient.newClientBuilder()
                            .gatewayAddress(ZEEBE_ADDRESS)
                            .credentialsProvider(credentialsProvider)
                            .build();

            System.out.println("✓ Conectado com sucesso!\n");

            // Preparar variáveis da mensagem
            Map<String, Object> variables = new HashMap<>();
            variables.put("stockAtualizado", true);

            System.out.println("Publicando mensagem de reposição de stock...");
            System.out.println("  - Message Name: MensagemMateriaisRepostos");
            System.out.println("  - Correlation Key: " + numeroSerie);
            System.out.println("  - Variables: stockAtualizado = true\n");

            // Publicar mensagem
            client.newPublishMessageCommand()
                    .messageName("MensagemMateriaisRepostos")
                    .correlationKey(numeroSerie)
                    .variables(variables)
                    .send()
                    .join();

            System.out.println("========================================");
            System.out.println("✓ STOCK REPOSTO COM SUCESSO!");
            System.out.println("========================================");
            System.out.println("\nMensagem publicada ao Camunda.");
            System.out.println("O processo de produção deve continuar automaticamente.\n");

            client.close();
            scanner.close();

        } catch (Exception e) {
            System.err.println("\nErro ao publicar mensagem:");
            e.printStackTrace();
        }
    }
}