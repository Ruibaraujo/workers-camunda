package com.amplificadores.quality.handler;

import com.amplificadores.quality.service.QualityControlService;
import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.client.api.worker.JobClient;
import io.camunda.zeebe.client.api.worker.JobHandler;

import java.util.HashMap;
import java.util.Map;

public class AlertarTecnicoBurninHandler implements JobHandler {

    private final QualityControlService qcService = new QualityControlService();

    @Override
    public void handle(JobClient client, ActivatedJob job) throws Exception {
        // Obter variáveis do processo
        final Map<String, Object> inputVariables = job.getVariablesAsMap();

        // Ler informações do produto em Burn-In
        final String numeroSerie = (String) inputVariables.getOrDefault("numeroSerie", "SERIE-DESCONHECIDA");
        final String modelo = (String) inputVariables.getOrDefault("modelo", "MODELO-DESCONHECIDO");
        final String tecnicoInspecao = (String) inputVariables.getOrDefault("tecnico_inspecao", "TECNICO-DESCONHECIDO");

        System.out.println("\n[WORKER CQ] ⚠️  TIMER BOUNDARY EVENT DISPARADO!");
        System.out.println("[WORKER CQ] Burn-In excedeu 12 horas - Alertando técnico...");
        System.out.println("[WORKER CQ] Job Key: " + job.getKey());
        System.out.println("[WORKER CQ] Process Instance Key: " + job.getProcessInstanceKey());
        System.out.println("[WORKER CQ] Número de Série: " + numeroSerie);
        System.out.println("[WORKER CQ] Modelo: " + modelo);
        System.out.println("[WORKER CQ] Técnico Responsável: " + tecnicoInspecao);

        // Chamar o serviço para enviar alerta ao técnico
        final String alertaId = qcService.alertarTecnicoBurninTimeout(
                numeroSerie,
                modelo,
                tecnicoInspecao
        );

        // Preparar variáveis de output para devolver ao processo
        final Map<String, Object> outputVariables = new HashMap<>();
        outputVariables.put("alertaBurninId", alertaId);
        outputVariables.put("timestampAlertaBurnin", System.currentTimeMillis());
        outputVariables.put("statusAlertaBurnin", "ENVIADO");

        // Completar o job
        client.newCompleteCommand(job.getKey())
                .variables(outputVariables)
                .send()
                .join();

        System.out.println("[WORKER CQ] Alerta de Burn-In timeout enviado com sucesso!");
        System.out.println("[WORKER CQ] Alerta ID: " + alertaId + "\n");
    }
}