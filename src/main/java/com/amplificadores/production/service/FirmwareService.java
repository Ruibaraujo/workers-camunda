package com.amplificadores.production.service;

import java.util.Random;

public class FirmwareService {

    private final Random random = new Random();

    public boolean integrarFirmware(String modelo, String numeroSerie) {
        System.out.println("[FIRMWARE] Iniciando upload de firmware para " + modelo + "...");

        // Simula processo de integração (2 segundos)
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Simula 70% de sucesso, 30% de falha (para testes)
        boolean sucesso = random.nextInt(100) < 70;

        if (sucesso) {
            System.out.println("[FIRMWARE] Upload concluído");
            System.out.println("[FIRMWARE] Firmware carregado no DSP");
            System.out.println("[FIRMWARE] Tone profiles instalados");
            System.out.println("[FIRMWARE] Impulse Responses (IRs) carregados");
        } else {
            System.out.println("[FIRMWARE] Falha na comunicação com DSP");
        }

        return sucesso;
    }

    public String getVersaoFirmware(String modelo) {
        // Versões de firmware por modelo
        switch (modelo) {
            case "VAL_100W":
                return "DSP-VAL-v2.3.1";
            case "VAL_50W":
                return "DSP-VAL-v2.3.1";
            case "TRS_100W":
                return "DSP-TRS-v1.8.4";
            case "TRS_50W":
                return "DSP-TRS-v1.8.4";
            default:
                return "DSP-GENERIC-v1.0.0";
        }
    }
}