package com.amplificadores.production.handler;

import com.amplificadores.production.service.StockService;
import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.client.api.worker.JobClient;
import io.camunda.zeebe.client.api.worker.JobHandler;

import java.util.HashMap;
import java.util.Map;

public class VerificarDisponibilidadeHandler implements JobHandler {

    StockService stockService = new StockService();

    @Override
    public void handle(JobClient client, ActivatedJob job) throws Exception {
        final Map<String, Object> inputVariables = job.getVariablesAsMap();
        final String modelo = (String) inputVariables.getOrDefault("modelo", "DESCONHECIDO");

        System.out.println("\n[WORKER] Verificando disponibilidade de componentes...");
        System.out.println("[WORKER] Modelo: " + modelo);

        // Verifica se há indicação de stock atualizado
        Boolean stockAtualizado = (Boolean) inputVariables.get("stockAtualizado");
        if (stockAtualizado != null && stockAtualizado) {
            System.out.println("[WORKER] Detectado: Stock foi reposto!");
        }

        // Chamar serviço que verifica stock (passa TODAS as variáveis)
        boolean componentesDisponiveis = stockService.verificarStock(modelo, inputVariables);
        String componentesEmFalta = "";

        if (!componentesDisponiveis) {
            componentesEmFalta = stockService.getComponentesEmFalta(modelo);
        }

        System.out.println("[WORKER] Componentes disponíveis: " + componentesDisponiveis);
        if (!componentesDisponiveis) {
            System.out.println("[WORKER] Componentes em falta: " + componentesEmFalta);
        }

        // Preparar variáveis de output
        final Map<String, Object> outputVariables = new HashMap<>();
        outputVariables.put("componentesDisponiveis", componentesDisponiveis);
        outputVariables.put("componentesEmFalta", componentesEmFalta);

        // Completar o job
        client.newCompleteCommand(job.getKey())
                .variables(outputVariables)
                .send()
                .join();

        System.out.println("[WORKER] Verificação completada!\n");
    }
}