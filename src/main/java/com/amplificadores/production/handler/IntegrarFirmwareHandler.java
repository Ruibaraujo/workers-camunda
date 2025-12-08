package com.amplificadores.production.handler;

import com.amplificadores.production.service.FirmwareService;
import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.client.api.worker.JobClient;
import io.camunda.zeebe.client.api.worker.JobHandler;

import java.util.HashMap;
import java.util.Map;

public class IntegrarFirmwareHandler implements JobHandler {

    private final FirmwareService firmwareService = new FirmwareService();

    @Override
    public void handle(JobClient client, ActivatedJob job) throws Exception {
        final Map<String, Object> inputVariables = job.getVariablesAsMap();
        final String numeroSerie = (String) inputVariables.getOrDefault("numeroSerie", "DESCONHECIDO");
        final String modelo = (String) inputVariables.getOrDefault("modelo", "DESCONHECIDO");

        System.out.println("\n[WORKER] Integrando firmware DSP...");
        System.out.println("[WORKER] Número de Série: " + numeroSerie);
        System.out.println("[WORKER] Modelo: " + modelo);

        try {
            // Simular integração de firmware
            boolean sucesso = firmwareService.integrarFirmware(modelo, numeroSerie);

            if (sucesso) {
                final Map<String, Object> outputVariables = new HashMap<>();
                outputVariables.put("firmwareIntegrado", true);
                outputVariables.put("versaoFirmware", firmwareService.getVersaoFirmware(modelo));
                outputVariables.put("dataIntegracao", System.currentTimeMillis());

                System.out.println("[WORKER] ✓ Firmware integrado com sucesso!");
                System.out.println("[WORKER] Versão: " + firmwareService.getVersaoFirmware(modelo));

                client.newCompleteCommand(job.getKey())
                        .variables(outputVariables)
                        .send()
                        .join();

            } else {
                System.err.println("[WORKER] ✗ Erro na integração de firmware!");

                throw new Exception("Falha ao carregar firmware no DSP");
            }

        } catch (Exception e) {
            System.err.println("[WORKER] Erro crítico: " + e.getMessage());

            // Lança BpmnError para ser capturado pelo boundary event (error_evt_integracao_firmware)
            client.newThrowErrorCommand(job.getKey())
                    .errorCode("ERRO_INTEGRACAO_FIRMWARE")
                    .errorMessage("Falha na integração: " + e.getMessage())
                    .send()
                    .join();
        }
    }
}