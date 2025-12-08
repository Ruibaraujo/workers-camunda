package com.amplificadores.production;

import com.amplificadores.production.handler.*;
import io.camunda.zeebe.client.ZeebeClient;
import io.camunda.zeebe.client.api.worker.JobWorker;
import io.camunda.zeebe.client.impl.oauth.OAuthCredentialsProvider;
import io.camunda.zeebe.client.impl.oauth.OAuthCredentialsProviderBuilder;

import java.time.Duration;
import java.util.Scanner;

public class ProductionApplication {
    private static final String ZEEBE_ADDRESS = "dfdb8d36-5bf6-4b20-be42-8205ce0805f0.bru-2.zeebe.camunda.io:443";
    private static final String ZEEBE_CLIENT_ID = "xXRYsnLq6WXSNEAGZcnv8Unw_dO3EyDl";
    private static final String ZEEBE_CLIENT_SECRET = "XYRc4jYEf2Aqb9FhiG1uDOrmlJMdzwvhIP9TsQyeQVC3aI~PeDX3EE_mhbQkbdz7";
    private static final String ZEEBE_AUTHORIZATION_SERVER_URL = "https://login.cloud.camunda.io/oauth/token";
    private static final String ZEEBE_TOKEN_AUDIENCE = "zeebe.camunda.io";

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("Camunda Workers - Produção de Amplificadores");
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
            System.out.println("A registar workers...");

            // Worker 1: Notificar Falta de Material
            final JobWorker notificarFaltaMaterialWorker =
                    client.newWorker()
                            .jobType("notificar-falta-material")
                            .handler(new NotificarFaltaMaterialHandler())
                            .timeout(Duration.ofSeconds(10).toMillis())
                            .name("notificar-falta-material-worker")
                            .open();
            System.out.println("Worker 'notificar-falta-material' registado!");

            // Worker 2: Verificar Disponibilidade
            final JobWorker verificarDisponibilidadeWorker =
                    client.newWorker()
                            .jobType("verificar-disponibilidade-componentes")
                            .handler(new VerificarDisponibilidadeHandler())
                            .timeout(Duration.ofSeconds(10).toMillis())
                            .name("verificar-disponibilidade-worker")
                            .open();
            System.out.println("Worker 'verificar-disponibilidade-componentes' registado!");

            // Worker 3: Integrar Firmware
            final JobWorker integrarFirmwareWorker =
                    client.newWorker()
                            .jobType("integrar-firmware")
                            .handler(new IntegrarFirmwareHandler())
                            .timeout(Duration.ofSeconds(10).toMillis())
                            .name("integrar-firmware-worker")
                            .open();
            System.out.println("Worker 'integrar-firmware' registado!");

            // Worker 4: Escalar para Engenharia
            final JobWorker escalarEngenhariaWorker =
                    client.newWorker()
                            .jobType("escalar-para-engenharia")
                            .handler(new EscalarEngenhariaHandler())
                            .timeout(Duration.ofSeconds(10).toMillis())
                            .name("escalar-engenharia-worker")
                            .open();
            System.out.println("✓ Worker 'escalar-para-engenharia' registado!");

            // Worker 5: Registar Perda no Sistema de Inventário
            final JobWorker registarPerdaWorker =
                    client.newWorker()
                            .jobType("registar-perda-inventario")
                            .handler(new RegistarPerdaHandler())
                            .timeout(Duration.ofSeconds(10).toMillis())
                            .name("registar-perda-worker")
                            .open();
            System.out.println("✓ Worker 'registar-perda-inventario' registado!");

            System.out.println("\n========================================");
            System.out.println("Workers ativos e aguardando jobs...");
            System.out.println("Pressiona ENTER para parar");
            System.out.println("========================================\n");

            // Worker 6: Atualizar Estado e Transferência
            final JobWorker atualizarEstadoWorker =
                    client.newWorker()
                            .jobType("atualizar-estado-transferencia")
                            .handler(new AtualizarEstadoHandler())
                            .timeout(Duration.ofSeconds(10).toMillis())
                            .name("atualizar-estado-worker")
                            .open();
            System.out.println("✓ Worker 'atualizar-estado-transferencia' registado!");

            // Worker 7: Gerar Relatório de Produção
            final JobWorker gerarRelatorioWorker =
                    client.newWorker()
                            .jobType("gerar-relatorio-producao")
                            .handler(new GerarRelatorioHandler())
                            .timeout(Duration.ofSeconds(10).toMillis())
                            .name("gerar-relatorio-worker")
                            .open();
            System.out.println("✓ Worker 'gerar-relatorio-producao' registado!");

            // Worker 8: Solicitar Novo PCB e Registar Descarte
            final JobWorker solicitarNovoPCBWorker =
                    client.newWorker()
                            .jobType("solicitar-novo-pcb")
                            .handler(new SolicitarNovoPCBHandler())
                            .timeout(Duration.ofSeconds(10).toMillis())
                            .name("solicitar-novo-pcb-worker")
                            .open();
            System.out.println("✓ Worker 'solicitar-novo-pcb' registado!");

            // Worker 9: Enviar Mensagem para Controlo de Qualidade (NOVO!)
            final JobWorker enviarMensagemCQWorker =
                    client.newWorker()
                            .jobType("enviar-mensagem-cq")
                            .handler(new EnviarMensagemCQHandler(client))
                            .timeout(Duration.ofSeconds(10).toMillis())
                            .name("enviar-mensagem-cq-worker")
                            .open();
            System.out.println("✓ Worker 'enviar-mensagem-cq' registado!");

            new Scanner(System.in).nextLine();

            System.out.println("\nA encerrar workers...");

            notificarFaltaMaterialWorker.close();
            verificarDisponibilidadeWorker.close();
            integrarFirmwareWorker.close();
            escalarEngenhariaWorker.close();
            registarPerdaWorker.close();
            atualizarEstadoWorker.close();
            gerarRelatorioWorker.close();
            solicitarNovoPCBWorker.close();
            enviarMensagemCQWorker.close();
            client.close();

            System.out.println("Aplicação terminada.");

        } catch (Exception e) {
            System.err.println("Erro ao estabelecer ligação ao Camunda Cloud:");
            e.printStackTrace();
        }
    }
}

//enviar-mensagem-cq