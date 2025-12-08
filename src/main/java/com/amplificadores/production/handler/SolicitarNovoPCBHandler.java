package com.amplificadores.production.handler;

import com.amplificadores.production.service.ArmazemService;
import com.amplificadores.production.service.InventarioService;
import com.amplificadores.production.service.NotificacaoService;
import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.client.api.worker.JobClient;
import io.camunda.zeebe.client.api.worker.JobHandler;

import java.util.HashMap;
import java.util.Map;

public class SolicitarNovoPCBHandler implements JobHandler {

    private final ArmazemService armazemService = new ArmazemService();
    private final InventarioService inventarioService = new InventarioService();
    private final NotificacaoService notificacaoService = new NotificacaoService();

    @Override
    public void handle(JobClient client, ActivatedJob job) throws Exception {
        final Map<String, Object> inputVariables = job.getVariablesAsMap();
        final String numeroSerie = (String) inputVariables.getOrDefault("numeroSerie", "DESCONHECIDO");
        final String modelo = (String) inputVariables.getOrDefault("modelo", "DESCONHECIDO");
        final String numeroPCBAnterior = (String) inputVariables.getOrDefault("numeroPCB", "DESCONHECIDO");

        System.out.println("\n========================================");
        System.out.println("SOLICITAR NOVO PCB E REGISTAR DESCARTE");
        System.out.println("========================================");
        System.out.println("Número de Série: " + numeroSerie);
        System.out.println("Modelo: " + modelo);
        System.out.println("PCB Defeituosa: " + numeroPCBAnterior);

        // 1. Registar descarte da PCB anterior
        System.out.println("\n[1/3] Registando descarte da PCB defeituosa...");
        inventarioService.registarDescartePCB(numeroPCBAnterior, "PCB irreparável após testes elétricos");

        // 2. Solicitar nova PCB ao armazém
        System.out.println("[2/3] Solicitando nova PCB ao armazém...");
        String novaPCB = armazemService.solicitarNovaPCB(modelo);

        // 3. Enviar notificação
        System.out.println("[3/3] Notificando armazém e produção...");
        notificacaoService.notificarSubstituicaoPCB(numeroSerie, numeroPCBAnterior, novaPCB);

        System.out.println("\n✓ PCB anterior descartada: " + numeroPCBAnterior);
        System.out.println("✓ Nova PCB solicitada: " + novaPCB);
        System.out.println("✓ Notificações enviadas");
        System.out.println("========================================\n");

        // Output variables
        final Map<String, Object> outputVariables = new HashMap<>();
        outputVariables.put("numeroPCB", novaPCB);
        outputVariables.put("pcbSubstituida", true);
        outputVariables.put("pcbAnteriorDescartada", numeroPCBAnterior);
        outputVariables.put("dataSubstituicaoPCB", System.currentTimeMillis());

        client.newCompleteCommand(job.getKey())
                .variables(outputVariables)
                .send()
                .join();

        System.out.println("[WORKER] Processo pode continuar com nova PCB.\n");
    }
}