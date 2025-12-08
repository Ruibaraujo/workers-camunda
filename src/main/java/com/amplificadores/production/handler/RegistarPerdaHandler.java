package com.amplificadores.production.handler;

import com.amplificadores.production.service.InventarioService;
import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.client.api.worker.JobClient;
import io.camunda.zeebe.client.api.worker.JobHandler;

import java.util.HashMap;
import java.util.Map;

public class RegistarPerdaHandler implements JobHandler {

    private final InventarioService inventarioService = new InventarioService();

    @Override
    public void handle(JobClient client, ActivatedJob job) throws Exception {
        final Map<String, Object> inputVariables = job.getVariablesAsMap();
        final String numeroSerie = (String) inputVariables.getOrDefault("numeroSerie", "DESCONHECIDO");
        final String modelo = (String) inputVariables.getOrDefault("modelo", "DESCONHECIDO");
        final String motivoDescarte = (String) inputVariables.getOrDefault("observacoesDiagnostico", "Unidade irreparável");

        System.out.println("\n========================================");
        System.out.println("REGISTO DE PERDA NO INVENTÁRIO");
        System.out.println("========================================");
        System.out.println("Número de Série: " + numeroSerie);
        System.out.println("Modelo: " + modelo);
        System.out.println("Motivo: " + motivoDescarte);

        // Simula registo no sistema MES/ERP
        String registoPerdaId = inventarioService.registarPerdaInventario(numeroSerie, modelo, motivoDescarte);

        System.out.println("\n✓ Perda registada no sistema");
        System.out.println("✓ ID do Registo: " + registoPerdaId);
        System.out.println("✓ Stock ajustado");
        System.out.println("✓ Relatório de qualidade atualizado");
        System.out.println("========================================\n");

        // Output variables
        final Map<String, Object> outputVariables = new HashMap<>();
        outputVariables.put("registoPerdaId", registoPerdaId);
        outputVariables.put("dataRegistoPerda", System.currentTimeMillis());
        outputVariables.put("statusInventario", "PERDA_REGISTADA");
        outputVariables.put("unidadeDescartada", true);

        client.newCompleteCommand(job.getKey())
                .variables(outputVariables)
                .send()
                .join();

        System.out.println("[WORKER] Registo de perda completado.\n");
    }
}