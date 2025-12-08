package com.amplificadores.production.service;

import java.util.Map;

public class StockService {

    public boolean verificarStock(String modelo, Map<String, Object> variables) {
        // Verifica se armazém sinalizou stock reposto
        Boolean stockAtualizado = (Boolean) variables.get("stockAtualizado");

        if (stockAtualizado != null && stockAtualizado) {
            System.out.println("[STOCK] Stock foi reposto! Todos componentes disponíveis.");
            return true;
        }

        // Lógica normal (primeira verificação)
        if (modelo.equals("TRS_100W") || modelo.equals("TRS_50W")) {
            return true;
        } else if (modelo.equals("VAL_100W") || modelo.equals("VAL_50W")) {
            return false;
        }

        // Modelo desconhecido
        return false;
    }

    public String getComponentesEmFalta(String modelo) {
        if (modelo.equals("VAL_100W") || modelo.equals("VAL_50W")) {
            return "Válvulas ECC83, Transformador de válvulas";
        }
        return "Componentes do modelo " + modelo;
    }
}