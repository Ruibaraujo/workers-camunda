package com.amplificadores.quality.handler;

import com.amplificadores.quality.service.DocumentacaoService;
import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.client.api.worker.JobClient;
import io.camunda.zeebe.client.api.worker.JobHandler;

import java.util.HashMap;
import java.util.Map;

public class GerarRelatorioQualidadeHandler implements JobHandler {

    private final DocumentacaoService docService = new DocumentacaoService();

    @Override
    public void handle(JobClient client, ActivatedJob job) throws Exception {
        // Obter variáveis do processo
        final Map<String, Object> inputVariables = job.getVariablesAsMap();

        // Ler informações do produto
        final String numeroSerie = (String) inputVariables.getOrDefault("numeroSerie", "SERIE-DESCONHECIDA");
        final String modelo = (String) inputVariables.getOrDefault("modelo", "MODELO-DESCONHECIDO");
        final String idOrdemProducao = (String) inputVariables.getOrDefault("idOrdemProducao", "OP-DESCONHECIDA");

        // Ler resultados de todos os testes
        final String resultadoInspecao = (String) inputVariables.getOrDefault("resultadoInspecao", "N/A");
        final String resultadoAudio = (String) inputVariables.getOrDefault("resultadoAudio", "N/A");
        final String resultadoSeguranca = (String) inputVariables.getOrDefault("resultadoSeguranca", "N/A");
        final String resultadoBurnIn = (String) inputVariables.getOrDefault("resultadoBurnIn", "N/A");
        final String resultadoEMC = (String) inputVariables.getOrDefault("resultadoEMC", "N/A");

        // Ler decisão final da DMN
        // A DMN retorna um Map com os outputs, não uma String direta
        String decisaoFinal = "PENDENTE";
        String motivoRejeicao = null;

        Object decisaoObj = inputVariables.get("decisaoFinal");
        if (decisaoObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> decisaoMap = (Map<String, Object>) decisaoObj;
            decisaoFinal = (String) decisaoMap.getOrDefault("decisaoFinal", "PENDENTE");
            motivoRejeicao = (String) decisaoMap.get("motivoRejeicao");
        } else if (decisaoObj instanceof String) {
            // Caso a variável já seja String diretamente (fallback)
            decisaoFinal = (String) decisaoObj;
        }

        System.out.println("\n[WORKER CQ] Gerando relatório final de qualidade...");
        System.out.println("[WORKER CQ] Job Key: " + job.getKey());
        System.out.println("[WORKER CQ] Process Instance Key: " + job.getProcessInstanceKey());
        System.out.println("[WORKER CQ] Número de Série: " + numeroSerie);
        System.out.println("[WORKER CQ] Decisão Final: " + decisaoFinal);
        if (motivoRejeicao != null) {
            System.out.println("[WORKER CQ] Motivo Rejeição: " + motivoRejeicao);
        }

        // Consolidar dados dos testes para o relatório
        Map<String, Object> dadosTestes = new HashMap<>();
        dadosTestes.put("resultadoInspecao", resultadoInspecao);
        dadosTestes.put("resultadoAudio", resultadoAudio);
        dadosTestes.put("resultadoSeguranca", resultadoSeguranca);
        dadosTestes.put("resultadoBurnIn", resultadoBurnIn);
        dadosTestes.put("resultadoEMC", resultadoEMC);

        // Adicionar motivo de rejeição se existir
        if (motivoRejeicao != null && !motivoRejeicao.isEmpty()) {
            dadosTestes.put("motivoRejeicao", motivoRejeicao);
        }

        // Adicionar medições técnicas se disponíveis
        if (inputVariables.containsKey("medicaoThd")) {
            dadosTestes.put("medicaoThd", inputVariables.get("medicaoThd"));
            dadosTestes.put("medicaoSnr", inputVariables.get("medicaoSnr"));
        }
        if (inputVariables.containsKey("medicaoTerra")) {
            dadosTestes.put("medicaoTerra", inputVariables.get("medicaoTerra"));
            dadosTestes.put("medicaoIsolamento", inputVariables.get("medicaoIsolamento"));
            dadosTestes.put("medicaoFuga", inputVariables.get("medicaoFuga"));
        }

        // Chamar o serviço para gerar o relatório
        final String urlRelatorioFinal = docService.gerarRelatorioQualidade(
                numeroSerie,
                modelo,
                idOrdemProducao,
                decisaoFinal,
                dadosTestes
        );

        // Preparar variáveis de output para devolver ao processo
        final Map<String, Object> outputVariables = new HashMap<>();
        outputVariables.put("url_relatorio_final", urlRelatorioFinal);
        outputVariables.put("timestampRelatorio", System.currentTimeMillis());
        outputVariables.put("statusRelatorio", "GERADO");
        // Adicionar decisaoFinal como String para uso nos gateways
        outputVariables.put("decisaoFinalString", decisaoFinal);
        if (motivoRejeicao != null) {
            outputVariables.put("motivoRejeicao", motivoRejeicao);
        }

        // Completar o job
        client.newCompleteCommand(job.getKey())
                .variables(outputVariables)
                .send()
                .join();

        System.out.println("[WORKER CQ] Relatório de qualidade gerado com sucesso!");
        System.out.println("[WORKER CQ] URL: " + urlRelatorioFinal + "\n");
    }
}