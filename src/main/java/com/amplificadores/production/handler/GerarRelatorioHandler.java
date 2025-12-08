package com.amplificadores.production.handler;

import com.amplificadores.production.service.RelatorioService;
import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.client.api.worker.JobClient;
import io.camunda.zeebe.client.api.worker.JobHandler;

import java.util.HashMap;
import java.util.Map;

public class GerarRelatorioHandler implements JobHandler {

    private final RelatorioService relatorioService = new RelatorioService();

    @Override
    public void handle(JobClient client, ActivatedJob job) throws Exception {
        final Map<String, Object> inputVariables = job.getVariablesAsMap();
        final String numeroSerie = (String) inputVariables.getOrDefault("numeroSerie", "DESCONHECIDO");
        final String modelo = (String) inputVariables.getOrDefault("modelo", "DESCONHECIDO");

        System.out.println("\n========================================");
        System.out.println("GERAÇÃO DE RELATÓRIO DE PRODUÇÃO");
        System.out.println("========================================");
        System.out.println("Número de Série: " + numeroSerie);
        System.out.println("Modelo: " + modelo);

        // Simula geração de relatório
        String caminhoRelatorio = relatorioService.gerarRelatorioProducao(numeroSerie, modelo, inputVariables);

        System.out.println("\n✓ Relatório gerado com sucesso");
        System.out.println("✓ Localização: " + caminhoRelatorio);
        System.out.println("✓ Formato: PDF");
        System.out.println("========================================\n");

        // Output variables
        final Map<String, Object> outputVariables = new HashMap<>();
        outputVariables.put("relatorioProducaoPath", caminhoRelatorio);
        outputVariables.put("relatorioGerado", true);
        outputVariables.put("dataGeracaoRelatorio", System.currentTimeMillis());

        client.newCompleteCommand(job.getKey())
                .variables(outputVariables)
                .send()
                .join();

        System.out.println("[WORKER] Relatório gerado.\n");
    }
}