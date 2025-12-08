package com.amplificadores.quality;

import com.amplificadores.quality.handler.*;
import io.camunda.zeebe.client.ZeebeClient;
import io.camunda.zeebe.client.api.worker.JobWorker;
import io.camunda.zeebe.client.impl.oauth.OAuthCredentialsProvider;
import io.camunda.zeebe.client.impl.oauth.OAuthCredentialsProviderBuilder;

import java.time.Duration;
import java.util.Scanner;

public class QualityControlApplication {
    private static final String ZEEBE_ADDRESS = "dfdb8d36-5bf6-4b20-be42-8205ce0805f0.bru-2.zeebe.camunda.io:443";
    private static final String ZEEBE_CLIENT_ID = "xXRYsnLq6WXSNEAGZcnv8Unw_dO3EyDl";
    private static final String ZEEBE_CLIENT_SECRET = "XYRc4jYEf2Aqb9FhiG1uDOrmlJMdzwvhIP9TsQyeQVC3aI~PeDX3EE_mhbQkbdz7";
    private static final String ZEEBE_AUTHORIZATION_SERVER_URL = "https://login.cloud.camunda.io/oauth/token";
    private static final String ZEEBE_TOKEN_AUDIENCE = "zeebe.camunda.io";

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("Camunda Workers - Controlo de Qualidade");
        System.out.println("========================================\n");

        final OAuthCredentialsProvider credentialsProvider =
                new OAuthCredentialsProviderBuilder()
                        .authorizationServerUrl(ZEEBE_AUTHORIZATION_SERVER_URL)
                        .audience(ZEEBE_TOKEN_AUDIENCE)
                        .clientId(ZEEBE_CLIENT_ID)
                        .clientSecret(ZEEBE_CLIENT_SECRET)
                        .build();

        try {
            System.out.println("A ligar ao Camunda Cloud...");
            final ZeebeClient client =
                    ZeebeClient.newClientBuilder()
                            .gatewayAddress(ZEEBE_ADDRESS)
                            .credentialsProvider(credentialsProvider)
                            .build();

            System.out.println("Ligado com sucesso!\n");
            System.out.println("A registar workers de Controlo de Qualidade...\n");

            // Worker 1: Notificar Produção sobre Devolução
            final JobWorker notificarDevolucaoWorker =
                    client.newWorker()
                            .jobType("service_notificar_devolucao")
                            .handler(new NotificarDevolucaoHandler())
                            .timeout(Duration.ofSeconds(10).toMillis())
                            .name("notificar-devolucao-worker")
                            .open();
            System.out.println("✓ Worker 'service_notificar_devolucao' registado!");

            // Worker 2: Alertar Técnico (Burn-In Timeout)
            final JobWorker alertarTecnicoWorker =
                    client.newWorker()
                            .jobType("service_alertar_tecnico")
                            .handler(new AlertarTecnicoBurninHandler())
                            .timeout(Duration.ofSeconds(10).toMillis())
                            .name("alertar-tecnico-worker")
                            .open();
            System.out.println("✓ Worker 'service_alertar_tecnico' registado!");

            // Worker 3: Registar no QMS (Quality Management System)
            final JobWorker registarQMSWorker =
                    client.newWorker()
                            .jobType("service_registo_qms")
                            .handler(new RegistarQMSHandler())
                            .timeout(Duration.ofSeconds(10).toMillis())
                            .name("registar-qms-worker")
                            .open();
            System.out.println("✓ Worker 'service_registo_qms' registado!");

            // Worker 4: Gerar Relatório de Qualidade Final
            final JobWorker gerarRelatorioWorker =
                    client.newWorker()
                            .jobType("service_gerar_relatorio")
                            .handler(new GerarRelatorioQualidadeHandler())
                            .timeout(Duration.ofSeconds(10).toMillis())
                            .name("gerar-relatorio-qualidade-worker")
                            .open();
            System.out.println("✓ Worker 'service_gerar_relatorio' registado!");

            // Worker 5: Arquivar Documentação
            final JobWorker arquivarDocWorker =
                    client.newWorker()
                            .jobType("service_arquivo_doc")
                            .handler(new ArquivarDocumentacaoHandler())
                            .timeout(Duration.ofSeconds(10).toMillis())
                            .name("arquivar-documentacao-worker")
                            .open();
            System.out.println("✓ Worker 'service_arquivo_doc' registado!");

            // Worker 6: Enviar Notificação CQ Concluído (End Event)
            final JobWorker notificarConclusaoWorker =
                    client.newWorker()
                            .jobType("enviar-notificacao-cq-concluido")
                            .handler(new EnviarNotificacaoCQConcluidoHandler(client))
                            .timeout(Duration.ofSeconds(10).toMillis())
                            .name("enviar-notificacao-cq-concluido-worker")
                            .open();
            System.out.println("✓ Worker 'enviar-notificacao-cq-concluido' registado!");

            System.out.println("\n========================================");
            System.out.println("Workers de CQ ativos e aguardando jobs...");
            System.out.println("Pressiona ENTER para parar");
            System.out.println("========================================\n");

            new Scanner(System.in).nextLine();

            System.out.println("\nA encerrar workers de Controlo de Qualidade...");

            notificarDevolucaoWorker.close();
            alertarTecnicoWorker.close();
            registarQMSWorker.close();
            gerarRelatorioWorker.close();
            arquivarDocWorker.close();
            notificarConclusaoWorker.close();
            client.close();

            System.out.println("Aplicação de Controlo de Qualidade terminada.");

        } catch (Exception e) {
            System.err.println("Erro ao estabelecer ligação ao Camunda Cloud:");
            e.printStackTrace();
        }
    }
}