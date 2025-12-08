package com.amplificadores.quality.handler;

import com.amplificadores.quality.service.DocumentacaoService;
import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.client.api.worker.JobClient;
import io.camunda.zeebe.client.api.worker.JobHandler;

import java.util.HashMap;
import java.util.Map;

public class ArquivarDocumentacaoHandler implements JobHandler {

    private final DocumentacaoService docService = new DocumentacaoService();

    @Override
    public void handle(JobClient client, ActivatedJob job) throws Exception {
        // Obter variáveis do processo
        final Map<String, Object> inputVariables = job.getVariablesAsMap();

        // Ler informações do produto
        final String numeroSerie = (String) inputVariables.getOrDefault("numeroSerie", "SERIE-DESCONHECIDA");
        final String modelo = (String) inputVariables.getOrDefault("modelo", "MODELO-DESCONHECIDO");
        final String idOrdemProducao = (String) inputVariables.getOrDefault("idOrdemProducao", "OP-DESCONHECIDA");
        final String decisaoFinal = (String) inputVariables.getOrDefault("decisaoFinal", "PENDENTE");
        final String urlRelatorioFinal = (String) inputVariables.getOrDefault("url_relatorio_final", "");

        System.out.println("\n[WORKER CQ] Arquivando documentação de CQ...");
        System.out.println("[WORKER CQ] Job Key: " + job.getKey());
        System.out.println("[WORKER CQ] Process Instance Key: " + job.getProcessInstanceKey());
        System.out.println("[WORKER CQ] Número de Série: " + numeroSerie);
        System.out.println("[WORKER CQ] Decisão Final: " + decisaoFinal);
        System.out.println("[WORKER CQ] Relatório: " + urlRelatorioFinal);

        // Preparar metadados do arquivo
        Map<String, Object> metadados = new HashMap<>();
        metadados.put("numeroSerie", numeroSerie);
        metadados.put("modelo", modelo);
        metadados.put("idOrdemProducao", idOrdemProducao);
        metadados.put("decisaoFinal", decisaoFinal);
        metadados.put("urlRelatorio", urlRelatorioFinal);
        metadados.put("processInstanceId", job.getProcessInstanceKey());

        // Incluir informações de revisão se existirem
        if (inputVariables.containsKey("comentarioRevisaoSupervisor")) {
            metadados.put("revisadoPorSupervisor", true);
            metadados.put("comentarioRevisao", inputVariables.get("comentarioRevisaoSupervisor"));
            metadados.put("supervisorRevisao", inputVariables.get("supervisor_revisao"));
        } else {
            metadados.put("revisadoPorSupervisor", false);
        }

        // Chamar o serviço para arquivar
        final String arquivoId = docService.arquivarDocumentacaoCQ(
                numeroSerie,
                modelo,
                decisaoFinal,
                metadados
        );

        // Preparar variáveis de output para devolver ao processo
        final Map<String, Object> outputVariables = new HashMap<>();
        outputVariables.put("arquivoDocumentacaoId", arquivoId);
        outputVariables.put("timestampArquivo", System.currentTimeMillis());
        outputVariables.put("statusArquivo", "ARQUIVADO");

        // Completar o job
        client.newCompleteCommand(job.getKey())
                .variables(outputVariables)
                .send()
                .join();

        System.out.println("[WORKER CQ] Documentação arquivada com sucesso!");
        System.out.println("[WORKER CQ] Arquivo ID: " + arquivoId);
        System.out.println("[WORKER CQ] ========================================\n");
    }
}