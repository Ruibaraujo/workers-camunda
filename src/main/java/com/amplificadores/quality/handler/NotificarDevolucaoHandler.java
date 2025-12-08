package com.amplificadores.quality.handler;

import com.amplificadores.quality.service.QualityControlService;
import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.client.api.worker.JobClient;
import io.camunda.zeebe.client.api.worker.JobHandler;

import java.util.HashMap;
import java.util.Map;

public class NotificarDevolucaoHandler implements JobHandler {

    private final QualityControlService qcService = new QualityControlService();

    @Override
    public void handle(JobClient client, ActivatedJob job) throws Exception {
        // Obter variáveis do processo
        final Map<String, Object> inputVariables = job.getVariablesAsMap();

        // Ler informações do produto reprovado
        final String numeroSerie = (String) inputVariables.getOrDefault("numeroSerie", "SERIE-DESCONHECIDA");
        final String modelo = (String) inputVariables.getOrDefault("modelo", "MODELO-DESCONHECIDO");
        final String idOrdemProducao = (String) inputVariables.getOrDefault("idOrdemProducao", "OP-DESCONHECIDA");
        final String resultadoInspecao = (String) inputVariables.getOrDefault("resultadoInspecao", "reprovado");
        final String motivoFalhaVisual = (String) inputVariables.getOrDefault("motivoFalhaVisual", "Defeito não especificado");

        System.out.println("\n[WORKER CQ] Processando notificação de devolução...");
        System.out.println("[WORKER CQ] Job Key: " + job.getKey());
        System.out.println("[WORKER CQ] Process Instance Key: " + job.getProcessInstanceKey());
        System.out.println("[WORKER CQ] Número de Série: " + numeroSerie);
        System.out.println("[WORKER CQ] Modelo: " + modelo);
        System.out.println("[WORKER CQ] Ordem de Produção: " + idOrdemProducao);

        // Chamar o serviço para enviar a notificação à produção
        final String ticketDevolucaoId = qcService.notificarProducaoDevolucao(
                numeroSerie,
                modelo,
                idOrdemProducao,
                resultadoInspecao,
                motivoFalhaVisual
        );

        // Preparar variáveis de output para devolver ao processo
        final Map<String, Object> outputVariables = new HashMap<>();
        outputVariables.put("ticketDevolucaoId", ticketDevolucaoId);
        outputVariables.put("statusDevolucao", "NOTIFICADA");
        outputVariables.put("timestampNotificacaoDevolucao", System.currentTimeMillis());

        // Completar o job
        client.newCompleteCommand(job.getKey())
                .variables(outputVariables)
                .send()
                .join();

        System.out.println("[WORKER CQ] Notificação de devolução enviada com sucesso!");
        System.out.println("[WORKER CQ] Ticket: " + ticketDevolucaoId + "\n");
    }
}