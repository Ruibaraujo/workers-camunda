package com.amplificadores.production.service;

public class InventarioService {

    public String registarPerdaInventario(String numeroSerie, String modelo, String motivo) {
        // Simula registo em sistema MES/ERP
        long timestamp = System.currentTimeMillis();
        String registoId = "LOSS-" + timestamp;

        System.out.println("[INVENTARIO] Acessando sistema MES...");
        System.out.println("[INVENTARIO] Tipo de perda: Defeito de Produção");
        System.out.println("[INVENTARIO] Categoria: " + getCategoriaPerda(modelo));
        System.out.println("[INVENTARIO] Valor estimado da perda: " + calcularValorPerda(modelo) + "€");

        // Em produção real:
        // - Chamaria API do ERP (SAP, Oracle, etc.)
        // - Atualizaria stock de produtos acabados (-1)
        // - Registaria perda financeira
        // - Atualizaria KPIs de qualidade (taxa de defeitos)
        // - Criaria entrada no relatório de desperdício

        return registoId;
    }

    public void registarDescartePCB(String numeroPCB, String motivo) {
        System.out.println("[INVENTARIO] Registando descarte de PCB...");
        System.out.println("[INVENTARIO] PCB: " + numeroPCB);
        System.out.println("[INVENTARIO] Motivo: " + motivo);
        System.out.println("[INVENTARIO] Categoria: Resíduo Eletrónico (REEE)");
        System.out.println("[INVENTARIO] Destino: Reciclagem certificada");

        // Em produção real:
        // - Registaria no sistema MES
        // - Atualizaria stock de PCBs defeituosas
        // - Criaria entrada no sistema de gestão de resíduos
        // - Geraria documentação para rastreabilidade ambiental
        // - Atualizaria KPIs de taxa de defeitos de PCB
    }

    private String getCategoriaPerda(String modelo) {
        if (modelo.startsWith("VAL")) {
            return "Amplificador Valvulado";
        } else if (modelo.startsWith("TRS")) {
            return "Amplificador Transistorizado";
        }
        return "Amplificador";
    }

    private double calcularValorPerda(String modelo) {
        switch (modelo) {
            case "VAL_100W":
                return 850.00;
            case "VAL_50W":
                return 650.00;
            case "TRS_100W":
                return 450.00;
            case "TRS_50W":
                return 350.00;
            default:
                return 500.00;
        }
    }
}