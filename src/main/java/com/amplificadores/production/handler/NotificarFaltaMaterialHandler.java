package com.amplificadores.production.handler;

import com.amplificadores.production.service.NotificacaoService;
import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.client.api.worker.JobClient;
import io.camunda.zeebe.client.api.worker.JobHandler;

import java.util.HashMap;
import java.util.Map;

public class NotificarFaltaMaterialHandler implements JobHandler {

    NotificacaoService notificacaoService = new NotificacaoService();

    @Override
    public void handle(JobClient client, ActivatedJob job) throws Exception {
        // Obter variáveis do processo
        final Map<String, Object> inputVariables = job.getVariablesAsMap();

        // Ler informações da ordem de produção
        final String numeroSerie = (String) inputVariables.getOrDefault("numeroSerie", "SERIE-DESCONHECIDA");
        final String modelo = (String) inputVariables.getOrDefault("modelo", "MODELO-DESCONHECIDO");
        final String componentesEmFalta = (String) inputVariables.getOrDefault("componentesEmFalta", "Componentes não especificados");

        System.out.println("\n[WORKER] Processando notificação de falta de material...");
        System.out.println("[WORKER] Job Key: " + job.getKey());
        System.out.println("[WORKER] Process Instance Key: " + job.getProcessInstanceKey());
        System.out.println("[WORKER] Número de Série: " + numeroSerie);
        System.out.println("[WORKER] Modelo: " + modelo);

        // Chamar o serviço para enviar a notificação
        final String pedidoReposicaoId = notificacaoService.enviarNotificacaoFaltaMaterial(
                numeroSerie,
                modelo,
                componentesEmFalta
        );

        // Preparar variáveis de output para devolver ao processo
        final Map<String, Object> outputVariables = new HashMap<>();
        outputVariables.put("pedidoReposicaoId", pedidoReposicaoId);
        outputVariables.put("dataNotificacao", System.currentTimeMillis());
        outputVariables.put("statusNotificacao", "ENVIADA");

        // Completar o job
        client.newCompleteCommand(job.getKey())
                .variables(outputVariables)
                .send()
                .join();

        System.out.println("[WORKER] Job completado com sucesso!\n");
    }
}