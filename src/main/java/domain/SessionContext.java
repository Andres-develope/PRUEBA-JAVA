package domain;

public class SessionContext {
    private static SessionContext instance;
    private User currentUser;

    private SessionContext() {}

    public static SessionContext getInstance() {
        if (instance == null) {
            instance = new SessionContext();
        }
        return instance;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }

    public boolean isAssistant() {
        return currentUser != null && currentUser.getRole() == User.Role.ASSISTANT;
    }

    public boolean isLibrarian() {
        return currentUser != null && currentUser.getRole() == User.Role.ASSISTANT;
    }

    public void logout() {
        this.currentUser = null;
    }

    public void login(User user) {
        this.currentUser = user;
    }

    public boolean hasPermission(String permission) {
        if (currentUser == null) {
            return false;
        }
        User.Role role = currentUser.getRole();
        switch (permission) {
            case "MANAGE_USERS":
                return role == User.Role.ADMIN;
            case "MANAGE_BOOKS":
                return role == User.Role.ADMIN || role == User.Role.ASSISTANT;
            default:
                return false;
        }
    }
}