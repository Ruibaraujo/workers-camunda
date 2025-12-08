package com.amplificadores.quality.handler;

import com.amplificadores.quality.service.QualityControlService;
import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.client.api.worker.JobClient;
import io.camunda.zeebe.client.api.worker.JobHandler;

import java.util.HashMap;
import java.util.Map;

public class RegistarQMSHandler implements JobHandler {

    private final QualityControlService qcService = new QualityControlService();

    @Override
    public void handle(JobClient client, ActivatedJob job) throws Exception {
        // Obter variáveis do processo
        final Map<String, Object> inputVariables = job.getVariablesAsMap();

        // Ler informações do produto
        final String numeroSerie = (String) inputVariables.getOrDefault("numeroSerie", "SERIE-DESCONHECIDA");
        final String modelo = (String) inputVariables.getOrDefault("modelo", "MODELO-DESCONHECIDO");
        final String idOrdemProducao = (String) inputVariables.getOrDefault("idOrdemProducao", "OP-DESCONHECIDA");
        final String tecnicoInspecao = (String) inputVariables.getOrDefault("tecnico_inspecao", "TECNICO-DESCONHECIDO");

        System.out.println("\n[WORKER CQ] Registando incidente no QMS...");
        System.out.println("[WORKER CQ] Job Key: " + job.getKey());
        System.out.println("[WORKER CQ] Process Instance Key: " + job.getProcessInstanceKey());
        System.out.println("[WORKER CQ] Número de Série: " + numeroSerie);
        System.out.println("[WORKER CQ] Tipo Incidente: BURN-IN TIMEOUT (>12h)");

        // Chamar o serviço para registar no QMS
        final String incidenteQMSId = qcService.registarIncidenteQMS(
                numeroSerie,
                modelo,
                idOrdemProducao,
                "BURN-IN_TIMEOUT",
                "Teste de aquecimento prolongado excedeu limite de 12 horas",
                tecnicoInspecao
        );

        // Preparar variáveis de output para devolver ao processo
        final Map<String, Object> outputVariables = new HashMap<>();
        outputVariables.put("incidenteQMSId", incidenteQMSId);
        outputVariables.put("timestampRegistoQMS", System.currentTimeMillis());
        outputVariables.put("categoriaIncidente", "BURN-IN_TIMEOUT");
        outputVariables.put("statusRegistoQMS", "REGISTADO");

        // Completar o job
        client.newCompleteCommand(job.getKey())
                .variables(outputVariables)
                .send()
                .join();

        System.out.println("[WORKER CQ] Incidente registado no QMS com sucesso!");
        System.out.println("[WORKER CQ] Incidente ID: " + incidenteQMSId + "\n");
    }
}