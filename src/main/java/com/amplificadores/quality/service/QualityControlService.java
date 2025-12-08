package com.amplificadores.quality.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class QualityControlService {

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    /**
     * Notifica o departamento de produção sobre produto reprovado na inspeção visual
     */
    public String notificarProducaoDevolucao(
            String numeroSerie,
            String modelo,
            String idOrdemProducao,
            String resultadoInspecao,
            String motivoFalha) {

        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║         NOTIFICAÇÃO: DEVOLUÇÃO À PRODUÇÃO                  ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println("┌─ Identificação do Produto ────────────────────────────────┐");
        System.out.println("│ Número de Série: " + numeroSerie);
        System.out.println("│ Modelo: " + modelo);
        System.out.println("│ Ordem de Produção: " + idOrdemProducao);
        System.out.println("├─ Motivo da Devolução ─────────────────────────────────────┤");
        System.out.println("│ Resultado Inspeção: " + resultadoInspecao.toUpperCase());
        System.out.println("│ Defeito Encontrado: " + motivoFalha);
        System.out.println("├─ Informações do Sistema ──────────────────────────────────┤");
        System.out.println("│ Data/Hora: " + LocalDateTime.now().format(formatter));
        System.out.println("└────────────────────────────────────────────────────────────┘");
        System.out.println(">> Notificação enviada ao Departamento de Produção");
        System.out.println(">> Produto será devolvido para correção do defeito");
        System.out.println("════════════════════════════════════════════════════════════\n");

        // Gera ID único para o ticket de devolução
        String ticketId = "DEV-CQ-" + System.currentTimeMillis();

        // Em produção real:
        // - Enviaria email para supervisor de produção
        // - Criaria ticket no sistema de gestão de não-conformidades
        // - Atualizaria status da OP no ERP
        // - Notificaria armazém para receber produto devolvido
        // - Geraria etiqueta de produto não-conforme

        return ticketId;
    }

    /**
     * Alerta técnico quando teste Burn-In excede limite de 12 horas
     */
    public String alertarTecnicoBurninTimeout(
            String numeroSerie,
            String modelo,
            String tecnicoResponsavel) {

        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║    ⚠️  ALERTA: BURN-IN EXCEDEU LIMITE DE TEMPO            ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println("┌─ Produto em Teste ────────────────────────────────────────┐");
        System.out.println("│ Número de Série: " + numeroSerie);
        System.out.println("│ Modelo: " + modelo);
        System.out.println("├─ Situação Crítica ────────────────────────────────────────┤");
        System.out.println("│ ⏰ Tempo de Burn-In: > 12 HORAS");
        System.out.println("│ 🔍 Ação Necessária: Verificação urgente do produto");
        System.out.println("│ 👤 Técnico Responsável: " + tecnicoResponsavel);
        System.out.println("├─ Possíveis Causas ────────────────────────────────────────┤");
        System.out.println("│ • Falha térmica no componente");
        System.out.println("│ • Defeito em válvula/transistor");
        System.out.println("│ • Problema no circuito de alimentação");
        System.out.println("└────────────────────────────────────────────────────────────┘");
        System.out.println(">> Alerta enviado via SMS/Email para: " + tecnicoResponsavel);
        System.out.println(">> Notificação push enviada para Dashboard CQ");
        System.out.println("════════════════════════════════════════════════════════════\n");

        // Gera ID único para o alerta
        String alertaId = "ALERT-BURNIN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // Em produção real:
        // - Enviaria SMS para telefone do técnico
        // - Enviaria email com prioridade alta
        // - Criaria notificação push no app mobile de CQ
        // - Registaria alerta no dashboard de tempo real
        // - Iniciaria timer para escalamento se não houver resposta

        return alertaId;
    }

    /**
     * Regista incidente no Quality Management System (QMS)
     */
    public String registarIncidenteQMS(
            String numeroSerie,
            String modelo,
            String idOrdemProducao,
            String categoriaIncidente,
            String descricaoIncidente,
            String tecnicoResponsavel) {

        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║         REGISTO NO QMS: INCIDENTE DE QUALIDADE            ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");
        System.out.println("┌─ Identificação ───────────────────────────────────────────┐");
        System.out.println("│ Produto: " + numeroSerie + " (" + modelo + ")");
        System.out.println("│ Ordem Produção: " + idOrdemProducao);
        System.out.println("├─ Detalhes do Incidente ───────────────────────────────────┤");
        System.out.println("│ Categoria: " + categoriaIncidente);
        System.out.println("│ Descrição: " + descricaoIncidente);
        System.out.println("│ Técnico: " + tecnicoResponsavel);
        System.out.println("│ Data/Hora: " + LocalDateTime.now().format(formatter));
        System.out.println("├─ Ações Automáticas ───────────────────────────────────────┤");
        System.out.println("│ ✓ Incidente registado no QMS");
        System.out.println("│ ✓ KPIs de qualidade atualizados");
        System.out.println("│ ✓ Dashboard de gestão notificado");
        System.out.println("└────────────────────────────────────────────────────────────┘");

        // Gera ID único para o incidente no QMS
        String incidenteId = "QMS-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) +
                "-" + String.format("%04d", (int) (Math.random() * 10000));

        System.out.println(">> Incidente ID: " + incidenteId);
        System.out.println("════════════════════════════════════════════════════════════\n");

        // Em produção real:
        // - Chamaria API do QMS (ex: SAP QM, Trackwise, MasterControl)
        // - Criaria Non-Conformance Report (NCR)
        // - Atualizaria métricas de qualidade (DPMO, FPY, etc.)
        // - Enviaria notificação para gestor de qualidade
        // - Iniciaria investigação 8D se necessário
        // - Atualizaria Pareto de defeitos

        return incidenteId;
    }
}