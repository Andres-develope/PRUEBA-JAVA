package controller;

import service.ReportService;

import java.util.HashMap;

public class ReportController {
    private final ReportService reportService;
    
    public ReportController() {
        this.reportService = new ReportService();
    }
    
    public HashMap<String, String> generateBookCatalogReport() {
        HashMap<String, String> response = new HashMap<>();
        
        try {
            String reportPath = reportService.generateBookCatalogReport();
            response.put("status", "200");
            response.put("message", "Reporte generado exitosamente: " + reportPath);
            return response;
        } catch (Exception e) {
            response.put("status", "500");
            response.put("message", "Error al generar reporte: " + e.getMessage());
            return response;
        }
    }
    
    public HashMap<String, String> generateOverdueLoansReport() {
        HashMap<String, String> response = new HashMap<>();
        
        try {
            String reportPath = reportService.generateOverdueLoansReport();
            response.put("status", "200");
            response.put("message", "Reporte de préstamos vencidos generado: " + reportPath);
            return response;
        } catch (Exception e) {
            response.put("status", "500");
            response.put("message", "Error al generar reporte: " + e.getMessage());
            return response;
        }
    }
    
    public HashMap<String, String> generateMembersReport() {
        HashMap<String, String> response = new HashMap<>();
        
        try {
            String reportPath = reportService.generateMembersReport();
            response.put("status", "200");
            response.put("message", "Reporte de miembros generado: " + reportPath);
            return response;
        } catch (Exception e) {
            response.put("status", "500");
            response.put("message", "Error al generar reporte: " + e.getMessage());
            return response;
        }
    }
}
