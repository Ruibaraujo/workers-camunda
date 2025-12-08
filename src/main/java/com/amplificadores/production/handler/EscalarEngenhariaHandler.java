package com.amplificadores.production.handler;

import com.amplificadores.production.service.EscalacaoService;
import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.client.api.worker.JobClient;
import io.camunda.zeebe.client.api.worker.JobHandler;

import java.util.HashMap;
import java.util.Map;

public class EscalarEngenhariaHandler implements JobHandler {

    private final EscalacaoService escalacaoService = new EscalacaoService();

    @Override
    public void handle(JobClient client, ActivatedJob job) throws Exception {
        final Map<String, Object> inputVariables = job.getVariablesAsMap();
        final String numeroSerie = (String) inputVariables.getOrDefault("numeroSerie", "DESCONHECIDO");
        final String modelo = (String) inputVariables.getOrDefault("modelo", "DESCONHECIDO");
        final String observacoesFirmware = (String) inputVariables.get("observacoesFirmware");

        System.out.println("\n========================================");
        System.out.println("ESCALAÇÃO PARA ENGENHARIA");
        System.out.println("========================================");
        System.out.println("Número de Série: " + numeroSerie);
        System.out.println("Modelo: " + modelo);
        System.out.println("Problema: Falha de firmware não resolvida");
        if (observacoesFirmware != null) {
            System.out.println("Observações: " + observacoesFirmware);
        }

        // Simula envio de notificação/ticket para engenharia
        String ticketId = escalacaoService.criarTicketEngenharia(numeroSerie, modelo, observacoesFirmware);

        System.out.println("\n✓ Ticket criado: " + ticketId);
        System.out.println("✓ Email enviado para equipa de engenharia");
        System.out.println("✓ Amplificador marcado para análise técnica");
        System.out.println("========================================\n");

        // Output variables
        final Map<String, Object> outputVariables = new HashMap<>();
        outputVariables.put("ticketEngenhariaId", ticketId);
        outputVariables.put("dataEscalacao", System.currentTimeMillis());
        outputVariables.put("statusEscalacao", "AGUARDANDO_ENGENHARIA");

        client.newCompleteCommand(job.getKey())
                .variables(outputVariables)
                .send()
                .join();

        System.out.println("[WORKER] Escalação completada. Aguardando resolução da engenharia...\n");
    }
}