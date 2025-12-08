package com.amplificadores.quality.handler;

import io.camunda.zeebe.client.ZeebeClient;
import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.client.api.worker.JobClient;
import io.camunda.zeebe.client.api.worker.JobHandler;

import java.util.HashMap;
import java.util.Map;

public class EnviarNotificacaoCQConcluidoHandler implements JobHandler {

    private final ZeebeClient zeebeClient;

    public EnviarNotificacaoCQConcluidoHandler(ZeebeClient zeebeClient) {
        this.zeebeClient = zeebeClient;
    }

    @Override
    public void handle(JobClient client, ActivatedJob job) throws Exception {
        // Obter variáveis do processo
        final Map<String, Object> inputVariables = job.getVariablesAsMap();

        // Ler variáveis principais
        final String numeroSerie = (String) inputVariables.getOrDefault("numeroSerie", "SERIE-DESCONHECIDA");
        final String urlRelatorioFinal = (String) inputVariables.getOrDefault("url_relatorio_final", "N/A");
        
        // Tratar decisaoFinal (pode vir como Map da DMN ou String)
        String decisaoFinalStr = "INDEFINIDA";
        Object decisaoObj = inputVariables.get("decisaoFinal");
        
        if (decisaoObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> decisaoMap = (Map<String, Object>) decisaoObj;
            decisaoFinalStr = (String) decisaoMap.getOrDefault("decisaoFinal", "INDEFINIDA");
        } else if (decisaoObj instanceof String) {
            decisaoFinalStr = (String) decisaoObj;
        }

        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║    ✅ PROCESSO CQ FINALIZADO: NOTIFICAÇÃO ENVIADA         ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println("┌─ Resultados Finais ───────────────────────────────────────┐");
        System.out.println("│ Número de Série: " + numeroSerie);
        System.out.println("│ Decisão Final CQ: " + decisaoFinalStr.toUpperCase());
        System.out.println("│ Relatório: " + urlRelatorioFinal);
        System.out.println("└────────────────────────────────────────────────────────────┘");

        // Preparar payload da mensagem de conclusão
        final Map<String, Object> messageVariables = new HashMap<>();
        messageVariables.put("numeroSerie", numeroSerie);
        messageVariables.put("decisaoFinal", decisaoFinalStr);
        messageVariables.put("urlRelatorio", urlRelatorioFinal);
        messageVariables.put("dataConclusao", System.currentTimeMillis());
        messageVariables.put("status", "CONCLUIDO");

        System.out.println(">> Publicando mensagem 'msg_cq_concluido'...");

        // Publicar mensagem de conclusão (útil para outros sistemas ouvirem)
        // Usa numeroSerie como correlationKey para manter consistência
        zeebeClient.newPublishMessageCommand()
                .messageName("msg_cq_concluido")
                .correlationKey(numeroSerie)
                .variables(messageVariables)
                .send()
                .join();

        System.out.println("✓ Mensagem de conclusão publicada com sucesso!");
        System.out.println("✓ Job 'enviar-notificacao-cq-concluido' completado.");
        System.out.println("════════════════════════════════════════════════════════════\n");

        // Completar o job
        client.newCompleteCommand(job.getKey())
                .send()
                .join();
    }
}
