package com.amplificadores.production.handler;

import com.amplificadores.production.service.MESService;
import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.client.api.worker.JobClient;
import io.camunda.zeebe.client.api.worker.JobHandler;

import java.util.HashMap;
import java.util.Map;

public class AtualizarEstadoHandler implements JobHandler {

    private final MESService mesService = new MESService();

    @Override
    public void handle(JobClient client, ActivatedJob job) throws Exception {
        final Map<String, Object> inputVariables = job.getVariablesAsMap();
        final String numeroSerie = (String) inputVariables.getOrDefault("numeroSerie", "DESCONHECIDO");
        final String modelo = (String) inputVariables.getOrDefault("modelo", "DESCONHECIDO");

        System.out.println("\n========================================");
        System.out.println("ATUALIZAÇÃO DE ESTADO E TRANSFERÊNCIA");
        System.out.println("========================================");
        System.out.println("Número de Série: " + numeroSerie);
        System.out.println("Modelo: " + modelo);

        // Simula atualização no MES
        mesService.atualizarEstado(numeroSerie, "PRODUCAO_CONCLUIDA", "AGUARDANDO_CQ");
        mesService.registarTransferencia(numeroSerie, "LINHA_PRODUCAO", "DEPARTAMENTO_CQ");

        System.out.println("\n✓ Estado atualizado no MES");
        System.out.println("✓ Localização: LINHA_PRODUCAO → DEPARTAMENTO_CQ");
        System.out.println("✓ Status: AGUARDANDO_CQ");
        System.out.println("========================================\n");

        // Output variables
        final Map<String, Object> outputVariables = new HashMap<>();
        outputVariables.put("estadoAtual", "AGUARDANDO_CQ");
        outputVariables.put("localizacaoAtual", "DEPARTAMENTO_CQ");
        outputVariables.put("dataTransferencia", System.currentTimeMillis());

        client.newCompleteCommand(job.getKey())
                .variables(outputVariables)
                .send()
                .join();

        System.out.println("[WORKER] Atualização completada.\n");
    }
}