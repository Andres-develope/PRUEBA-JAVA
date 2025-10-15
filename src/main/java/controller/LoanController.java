package controller;

import domain.Loan;
import errors.*;
import service.LoanService;

import java.io.InputStream;
import java.sql.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Properties;

public class LoanController {
    public HashMap<String, String> returnLoan(Integer loanId) {
        HashMap<String, String> response = new HashMap<>();
        try {
            if (loanId == null || loanId <= 0) {
                throw new BadRequestException("ID de préstamo inválido");
            }
            Loan loan = loanService.findLoanById(loanId);
            if (loan == null) {
                throw new NotFoundException("Préstamo no encontrado");
            }
            // Procesar devolución: actualizar préstamo, calcular multa, reponer stock
            loanService.processReturn(loan);
            response.put("message", "Préstamo devuelto exitosamente. Multa: $" + loan.getFine());
            response.put("status", "200");
            return response;
        } catch (BadRequestException e) {
            response.put("message", e.getMessage());
            response.put("status", "400");
            return response;
        } catch (NotFoundException e) {
            response.put("message", e.getMessage());
            response.put("status", "404");
            return response;
        } catch (ServiceException e) {
            response.put("message", "Error interno del servidor: " + e.getMessage());
            response.put("status", "500");
            return response;
        }
    }
    
    private final LoanService loanService;
    
    public LoanController() {
        this.loanService = new LoanService();
    }
    
    public HashMap<String, String> createLoan(Integer bookId, Integer memberId) {
        HashMap<String, String> response = new HashMap<>();
        try {
            if (bookId == null || bookId <= 0) {
                throw new BadRequestException("ID de libro inválido");
            }
            if (memberId == null || memberId <= 0) {
                throw new BadRequestException("ID de miembro inválido");
            }
            // Leer días de préstamo desde config.properties
            int diasPrestamo = 14;
            try (InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")) {
                if (input != null) {
                    Properties prop = new Properties();
                    prop.load(input);
                    String diasStr = prop.getProperty("loan.defaultDurationDays");
                    if (diasStr != null) diasPrestamo = Integer.parseInt(diasStr.trim());
                }
            } catch (Exception e) {
                // Si falla, usar valor por defecto
            }
            Date loanDate = new Date(System.currentTimeMillis());
            Date dueDate = new Date(System.currentTimeMillis() + diasPrestamo * 24L * 60L * 60L * 1000L);
            Loan loan = loanService.createLoan(bookId, memberId, loanDate, dueDate);
            response.put("message", "Préstamo creado exitosamente con ID: " + loan.getId());
            response.put("status", "201");
            return response;
            
        } catch (BadRequestException e) {
            response.put("message", e.getMessage());
            response.put("status", "400");
            return response;
        } catch (NotFoundException e) {
            response.put("message", e.getMessage());
            response.put("status", "404");
            return response;
        } catch (ConflictException e) {
            response.put("message", e.getMessage());
            response.put("status", "409");
            return response;
        } catch (ServiceException e) {
            response.put("message", "Error interno del servidor: " + e.getMessage());
            response.put("status", "500");
            return response;
        }
    }
    
    public HashMap<String, String> getLoanById(Integer id) {
        HashMap<String, String> response = new HashMap<>();
        try {
            if (id == null || id <= 0) {
                throw new BadRequestException("ID de préstamo inválido");
            }
            
            Loan loan = loanService.findLoanById(id);
            
            response.put("message", "Préstamo encontrado:\n" + loanToString(loan));
            response.put("status", "200");
            return response;
            
        } catch (BadRequestException e) {
            response.put("message", e.getMessage());
            response.put("status", "400");
            return response;
        } catch (NotFoundException e) {
            response.put("message", e.getMessage());
            response.put("status", "404");
            return response;
        } catch (ServiceException e) {
            response.put("message", "Error interno del servidor: " + e.getMessage());
            response.put("status", "500");
            return response;
        }
    }
    
    public HashMap<String, String> getAllLoans() {
        HashMap<String, String> response = new HashMap<>();
        try {
            List<Loan> loans = loanService.findAllLoans();
            
            if (loans.isEmpty()) {
                throw new NotFoundException("No se encontraron préstamos");
            }
            
            StringBuilder message = new StringBuilder("Préstamos encontrados:\n\n");
            for (Loan loan : loans) {
                message.append(loanToString(loan)).append("\n---\n");
            }
            
            response.put("message", message.toString());
            response.put("status", "200");
            return response;
            
        } catch (NotFoundException e) {
            response.put("message", e.getMessage());
            response.put("status", "404");
            return response;
        } catch (ServiceException e) {
            response.put("message", "Error interno del servidor: " + e.getMessage());
            response.put("status", "500");
            return response;
        }
    }
    
    public HashMap<String, String> getActiveLoans() {
        HashMap<String, String> response = new HashMap<>();
        try {
            List<Loan> loans = loanService.findActiveLoans();
            
            if (loans.isEmpty()) {
                throw new NotFoundException("No se encontraron préstamos activos");
            }
            
            StringBuilder message = new StringBuilder("Préstamos activos:\n\n");
            for (Loan loan : loans) {
                message.append(loanToString(loan)).append("\n---\n");
            }
            
            response.put("message", message.toString());
            response.put("status", "200");
            return response;
            
        } catch (NotFoundException e) {
            response.put("message", e.getMessage());
            response.put("status", "404");
            return response;
        } catch (ServiceException e) {
            response.put("message", "Error interno del servidor: " + e.getMessage());
            response.put("status", "500");
            return response;
        }
    }
    
    public HashMap<String, String> getOverdueLoans() {
        HashMap<String, String> response = new HashMap<>();
        try {
            List<Loan> loans = loanService.findOverdueLoans();
            
            if (loans.isEmpty()) {
                response.put("message", "No hay préstamos vencidos");
                response.put("status", "200");
                return response;
            }
            
            StringBuilder message = new StringBuilder("Préstamos vencidos:\n\n");
            for (Loan loan : loans) {
                message.append(loanToString(loan)).append("\n---\n");
            }
            
            response.put("message", message.toString());
            response.put("status", "200");
            return response;
            
        } catch (ServiceException e) {
            response.put("message", "Error interno del servidor: " + e.getMessage());
            response.put("status", "500");
            return response;
        }
    }
    
    private String loanToString(Loan loan) {
        StringBuilder sb = new StringBuilder();
        sb.append("ID: ").append(loan.getId()).append("\n");
        sb.append("Libro ID: ").append(loan.getBookId()).append("\n");
        sb.append("Miembro ID: ").append(loan.getMemberId()).append("\n");
        sb.append("Fecha préstamo: ").append(loan.getLoanDate()).append("\n");
        sb.append("Fecha vencimiento: ").append(loan.getDueDate()).append("\n");
        sb.append("Fecha devolución: ").append(loan.getReturnDate() != null ? loan.getReturnDate() : "No devuelto").append("\n");
        sb.append("Estado: ").append(loan.getStatus()).append("\n");
        sb.append("Multa: $").append(loan.getFine());
        return sb.toString();
    }
}
