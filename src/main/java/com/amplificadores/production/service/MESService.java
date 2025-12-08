package com.amplificadores.production.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MESService {

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public void atualizarEstado(String numeroSerie, String estadoAnterior, String estadoNovo) {
        System.out.println("[MES] Atualizando estado no sistema...");
        System.out.println("[MES] " + numeroSerie + ": " + estadoAnterior + " → " + estadoNovo);
        System.out.println("[MES] Timestamp: " + LocalDateTime.now().format(formatter));

        // Em produção real:
        // - Chamaria API REST do MES (ex: POST /api/producao/{id}/estado)
        // - Atualizaria base de dados de produção
        // - Trigger de notificações para dashboards
    }

    public void registarTransferencia(String numeroSerie, String origem, String destino) {
        System.out.println("[MES] A registar transferência física...");
        System.out.println("[MES] Origem: " + origem);
        System.out.println("[MES] Destino: " + destino);
        System.out.println("[MES] Responsável: Sistema Automático");

        // Em produção real:
        // - Atualizaria sistema WMS (Warehouse Management)
        // - Criaria ordem de movimentação interna
        // - Atualizaria tracking de localização em tempo real
        // - Integraria com sistema RFID se aplicável
    }
}