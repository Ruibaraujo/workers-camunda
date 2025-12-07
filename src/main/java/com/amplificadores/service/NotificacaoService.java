package com.amplificadores.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class NotificacaoService {

    public String enviarNotificacaoFaltaMaterial(
            final String numeroSerie,
            final String modelo,
            final String componentesEmFalta) {

        System.out.println("========================================");
        System.out.println("NOTIFICAÇÃO: FALTA DE MATERIAL");
        System.out.println("========================================");
        System.out.println("Número de Série: " + numeroSerie);
        System.out.println("Modelo: " + modelo);
        System.out.println("Componentes em Falta: " + componentesEmFalta);
        System.out.println("Data/Hora: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
        System.out.println("========================================");
        System.out.println("Notificação enviada ao Armazém!");
        System.out.println("Aguardando reposição de materiais...");
        System.out.println("========================================");

        // Simula a criação de um ID de pedido de reposição
        final String pedidoReposicaoId = "REP-" + System.currentTimeMillis();
        System.out.println("ID do Pedido de Reposição: " + pedidoReposicaoId);

        return pedidoReposicaoId;
    }
}