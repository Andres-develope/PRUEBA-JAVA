package controller;

import service.AuthService;
import domain.SessionContext;
import domain.User;

import java.util.HashMap;

public class AuthController {
    private final AuthService authService;
    private final SessionContext sessionContext;
    
    public AuthController() {
        this.authService = new AuthService();
        this.sessionContext = SessionContext.getInstance();
    }
    
    public HashMap<String, String> login(String username, String password) {
        HashMap<String, String> response = new HashMap<>();
        
        try {
            if (username == null || username.trim().isEmpty()) {
                response.put("status", "400");
                response.put("message", "El nombre de usuario es obligatorio");
                return response;
            }
            
            if (password == null || password.trim().isEmpty()) {
                response.put("status", "400");
                response.put("message", "La contraseña es obligatoria");
                return response;
            }
            
            User user = authService.authenticate(username, password);
            
            if (user == null) {
                response.put("status", "401");
                response.put("message", "Credenciales incorrectas");
                return response;
            }
            
            if (!user.isActive()) {
                response.put("status", "403");
                response.put("message", "Usuario inactivo. Contacte al administrador");
                return response;
            }
            
            sessionContext.login(user);
            
            response.put("status", "200");
            response.put("message", "Bienvenido " + user.getUsername() + " - Rol: " + user.getRole());
            response.put("role", user.getRole().toString());
            return response;
            
        } catch (Exception e) {
            response.put("status", "500");
            response.put("message", "Error al iniciar sesión: " + e.getMessage());
            return response;
        }
    }
    
    public HashMap<String, String> logout() {
        HashMap<String, String> response = new HashMap<>();
        
        try {
            sessionContext.logout();
            response.put("status", "200");
            response.put("message", "Sesión cerrada exitosamente");
            return response;
        } catch (Exception e) {
            response.put("status", "500");
            response.put("message", "Error al cerrar sesión: " + e.getMessage());
            return response;
        }
    }
    
    public User getCurrentUser() {
        return sessionContext.getCurrentUser();
    }
    
    public boolean isAuthenticated() {
        return sessionContext.isLoggedIn();
    }
}