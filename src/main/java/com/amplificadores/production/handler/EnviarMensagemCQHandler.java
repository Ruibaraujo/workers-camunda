package com.amplificadores.production.handler;

import io.camunda.zeebe.client.ZeebeClient;
import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.client.api.worker.JobClient;
import io.camunda.zeebe.client.api.worker.JobHandler;

import java.util.HashMap;
import java.util.Map;

public class EnviarMensagemCQHandler implements JobHandler {
    private final ZeebeClient zeebeClient;

    public EnviarMensagemCQHandler(ZeebeClient zeebeClient) {
        this.zeebeClient = zeebeClient;
    }

    @Override
    public void handle(JobClient client, ActivatedJob job) throws Exception {
        // Obter variáveis do processo de Produção
        final Map<String, Object> inputVariables = job.getVariablesAsMap();

        // Ler as 6 variáveis que vêm do End Event
        final String numeroSerie = (String) inputVariables.getOrDefault("numeroSerie", "SERIE-DESCONHECIDA");
        final String modelo = (String) inputVariables.getOrDefault("modelo", "MODELO-DESCONHECIDO");
        final String idOrdemProducao = (String) inputVariables.getOrDefault("idOrdemProducao", "OP-DESCONHECIDA");
        final String relatorioProducaoPath = (String) inputVariables.getOrDefault("relatorioProducaoPath", "");
        final String estadoAtual = (String) inputVariables.getOrDefault("estadoAtual", "");
        final Object dataTransferencia = inputVariables.getOrDefault("dataTransferencia", System.currentTimeMillis());

        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║    ENVIO DE MENSAGEM: PRODUÇÃO → CONTROLO DE QUALIDADE    ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println("┌─ Produto Finalizado ──────────────────────────────────────┐");
        System.out.println("│ Job Key: " + job.getKey());
        System.out.println("│ Process Instance: " + job.getProcessInstanceKey());
        System.out.println("├─ Dados do Produto ────────────────────────────────────────┤");
        System.out.println("│ Número de Série: " + numeroSerie);
        System.out.println("│ Modelo: " + modelo);
        System.out.println("│ Ordem de Produção: " + idOrdemProducao);
        System.out.println("│ Estado Atual: " + estadoAtual);
        System.out.println("└────────────────────────────────────────────────────────────┘");

        // Preparar payload da mensagem (o que vai ser enviado ao processo de CQ)
        final Map<String, Object> messageVariables = new HashMap<>();
        messageVariables.put("numeroSerie", numeroSerie);
        messageVariables.put("modelo", modelo);
        messageVariables.put("idOrdemProducao", idOrdemProducao);
        messageVariables.put("relatorioProducaoPath", relatorioProducaoPath);
        messageVariables.put("estadoAtual", estadoAtual);
        messageVariables.put("dataTransferencia", dataTransferencia);

        System.out.println(">> Publicando mensagem 'msg_amplificador_para_cq'...");

        // PUBLICAR MENSAGEM que vai iniciar o processo de CQ
        zeebeClient.newPublishMessageCommand()
                .messageName("msg_amplificador_para_cq")
                .correlationKey(numeroSerie)  // Usa numeroSerie como chave de correlação
                .variables(messageVariables)
                .send()
                .join();

        System.out.println("✓ Mensagem publicada com sucesso!");
        System.out.println("✓ Processo de Controlo de Qualidade deve iniciar agora");
        System.out.println("════════════════════════════════════════════════════════════\n");

        // Completar o job do End Event
        client.newCompleteCommand(job.getKey())
                .send()
                .join();

        System.out.println("[WORKER PRODUÇÃO] Job 'enviar-mensagem-cq' completado!\n");
    }
}