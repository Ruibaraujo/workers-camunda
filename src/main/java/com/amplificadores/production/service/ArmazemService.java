package com.amplificadores.production.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class ArmazemService {

    private final Random random = new Random();
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public String solicitarNovaPCB(String modelo) {
        System.out.println("[ARMAZEM] Processando pedido de nova PCB...");
        System.out.println("[ARMAZEM] Modelo: " + modelo);
        System.out.println("[ARMAZEM] Data/Hora: " + LocalDateTime.now().format(formatter));

        // Simula geração de número de PCB nova
        String novaPCB = gerarNumeroPCB(modelo);

        System.out.println("[ARMAZEM] PCB disponível em stock: " + novaPCB);
        System.out.println("[ARMAZEM] PCB alocada para produção");

        // Em produção real:
        // - Chamaria API do WMS (Warehouse Management System)
        // - Verificaria stock disponível de PCBs
        // - Criaria ordem de picking
        // - Atualizaria inventário
        // - Enviaria notificação para operador do armazém

        return novaPCB;
    }

    private String gerarNumeroPCB(String modelo) {
        // Gera número único de PCB baseado em modelo e timestamp
        String prefixo = modelo.startsWith("VAL") ? "PCB-VAL" : "PCB-TRS";
        int numero = 10000 + random.nextInt(90000);
        return prefixo + "-" + numero;
    }
}