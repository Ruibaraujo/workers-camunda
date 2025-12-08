package com.amplificadores.quality.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class DocumentacaoService {

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private final DateTimeFormatter fileFormatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    /**
     * Gera relatório final consolidado de qualidade
     */
    public String gerarRelatorioQualidade(
            String numeroSerie,
            String modelo,
            String idOrdemProducao,
            String decisaoFinal,
            Map<String, Object> dadosTestes) {

        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║      GERAÇÃO DE RELATÓRIO FINAL DE QUALIDADE              ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println("┌─ Identificação ───────────────────────────────────────────┐");
        System.out.println("│ Número de Série: " + numeroSerie);
        System.out.println("│ Modelo: " + modelo);
        System.out.println("│ Ordem de Produção: " + idOrdemProducao);
        System.out.println("├─ Resultados dos Testes ───────────────────────────────────┤");

        // Mostra resultados de todos os testes
        for (Map.Entry<String, Object> teste : dadosTestes.entrySet()) {
            String nomeTeste = teste.getKey();
            Object resultado = teste.getValue();

            if (nomeTeste.startsWith("resultado")) {
                String nomeFormatado = formatarNomeTeste(nomeTeste);
                String simbolo = "aprovado".equalsIgnoreCase(String.valueOf(resultado)) ? "✓" : "✗";
                System.out.println("│ " + simbolo + " " + nomeFormatado + ": " + resultado);
            } else if (nomeTeste.startsWith("medicao")) {
                String nomeFormatado = formatarNomeMedicao(nomeTeste);
                System.out.println("│   └─ " + nomeFormatado + ": " + resultado);
            }
        }

        System.out.println("├─ Decisão Final ───────────────────────────────────────────┤");
        String simboloFinal = "APROVADO".equalsIgnoreCase(decisaoFinal) ? "✓" : "✗";
        System.out.println("│ " + simboloFinal + " PRODUTO " + decisaoFinal.toUpperCase());
        System.out.println("├─ Informações do Relatório ───────────────────────────────┤");
        System.out.println("│ Data/Hora Geração: " + LocalDateTime.now().format(formatter));

        // Gera URL simulado do relatório (em produção seria um PDF real)
        String nomeArquivo = String.format("QC_Report_%s_%s.pdf",
                numeroSerie.replace("-", ""),
                LocalDateTime.now().format(fileFormatter));

        String urlRelatorio = "https://qualidade.amplificadores.com/reports/" + nomeArquivo;

        System.out.println("│ Nome do Arquivo: " + nomeArquivo);
        System.out.println("│ URL: " + urlRelatorio);
        System.out.println("└────────────────────────────────────────────────────────────┘");
        System.out.println(">> Relatório em PDF gerado com sucesso");
        System.out.println(">> Assinatura digital aplicada");
        System.out.println(">> Documento pronto para arquivo");
        System.out.println("════════════════════════════════════════════════════════════\n");

        // Em produção real:
        // - Geraria PDF usando biblioteca como iText ou Apache PDFBox
        // - Incluiria gráficos das medições técnicas
        // - Adicionaria fotos do produto (se houver)
        // - Aplicaria assinatura digital do técnico
        // - Faria upload para sistema de gestão documental (SharePoint, Alfresco)
        // - Geraria código QR com link para o relatório

        return urlRelatorio;
    }

    /**
     * Arquiva toda a documentação de CQ para rastreabilidade
     */
    public String arquivarDocumentacaoCQ(
            String numeroSerie,
            String modelo,
            String decisaoFinal,
            Map<String, Object> metadados) {

        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║           ARQUIVO DE DOCUMENTAÇÃO DE CQ                   ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println("┌─ Produto ─────────────────────────────────────────────────┐");
        System.out.println("│ Número de Série: " + numeroSerie);
        System.out.println("│ Modelo: " + modelo);
        System.out.println("│ Decisão Final: " + decisaoFinal.toUpperCase());
        System.out.println("├─ Documentos Arquivados ───────────────────────────────────┤");
        System.out.println("│ ✓ Formulário de Inspeção Visual");
        System.out.println("│ ✓ Resultados de Testes de Áudio");
        System.out.println("│ ✓ Certificado de Segurança Elétrica");
        System.out.println("│ ✓ Relatório de Burn-In");
        System.out.println("│ ✓ Testes de Compatibilidade Eletromagnética (EMC)");
        System.out.println("│ ✓ Decisão DMN de Certificações");
        System.out.println("│ ✓ Relatório Final Consolidado");

        // Verifica se houve revisão do supervisor
        boolean revisadoPorSupervisor = (Boolean) metadados.getOrDefault("revisadoPorSupervisor", false);
        if (revisadoPorSupervisor) {
            System.out.println("│ ✓ Relatório de Revisão do Supervisor");
            System.out.println("│   └─ Supervisor: " + metadados.get("supervisorRevisao"));
        }

        System.out.println("├─ Metadados do Arquivo ────────────────────────────────────┤");
        System.out.println("│ Process Instance: " + metadados.get("processInstanceId"));
        System.out.println("│ Data/Hora: " + LocalDateTime.now().format(formatter));

        // Gera ID único para o arquivo
        String arquivoId = String.format("ARC-CQ-%s-%s",
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")),
                numeroSerie.replace("-", ""));

        System.out.println("│ Arquivo ID: " + arquivoId);
        System.out.println("├─ Localização do Arquivo ──────────────────────────────────┤");

        // Define categoria de arquivo baseado na decisão
        String categoria = "APROVADO".equalsIgnoreCase(decisaoFinal) ? "APPROVED" : "REJECTED";
        String caminhoArquivo = String.format("/archive/quality/%s/%s/%s/",
                LocalDateTime.now().getYear(),
                categoria,
                modelo);

        System.out.println("│ Categoria: " + categoria);
        System.out.println("│ Caminho: " + caminhoArquivo);
        System.out.println("│ Retenção: 10 anos (regulamentação ISO 9001)");
        System.out.println("└────────────────────────────────────────────────────────────┘");
        System.out.println(">> Documentação arquivada com sucesso");
        System.out.println(">> Índice de pesquisa atualizado");
        System.out.println(">> Backup remoto sincronizado");
        System.out.println("════════════════════════════════════════════════════════════\n");

        // Em produção real:
        // - Criaria pacote ZIP com todos os documentos
        // - Faria upload para sistema de arquivo (DMS)
        // - Indexaria metadados para pesquisa futura
        // - Aplicaria política de retenção documental
        // - Enviaria cópia para backup off-site
        // - Atualizaria histórico de qualidade do produto
        // - Notificaria auditoria de qualidade

        return arquivoId;
    }

    private String formatarNomeTeste(String nomeTeste) {
        switch (nomeTeste) {
            case "resultadoInspecao": return "Inspeção Visual";
            case "resultadoAudio": return "Testes de Áudio";
            case "resultadoSeguranca": return "Segurança Elétrica";
            case "resultadoBurnIn": return "Burn-In (12h)";
            case "resultadoEMC": return "EMC";
            default: return nomeTeste;
        }
    }

    private String formatarNomeMedicao(String nomeMedicao) {
        switch (nomeMedicao) {
            case "medicaoThd": return "THD (%)";
            case "medicaoSnr": return "SNR (dB)";
            case "medicaoTerra": return "Resistência Terra (Ω)";
            case "medicaoIsolamento": return "Isolamento (MΩ)";
            case "medicaoFuga": return "Corrente Fuga (mA)";
            case "medicaoRadiacaoMax": return "Radiação Máx (dBμV/m)";
            case "medicaoConduzidaMax": return "Conduzida Máx (dBμV)";
            default: return nomeMedicao;
        }
    }
}