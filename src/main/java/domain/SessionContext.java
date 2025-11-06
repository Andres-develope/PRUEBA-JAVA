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
        return currentUser != null && currentUser.getRole() == User.Role.lIBRARIAN;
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
            case "CREATE_BOOKS":
                return role == User.Role.ADMIN || role == User.Role.ASSISTANT;
            case "UPDATE_BOOKS":
                return role == User.Role.ADMIN || role == User.Role.ASSISTANT;
            case "DELETE_BOOKS":
                return role == User.Role.ADMIN || role == User.Role.ASSISTANT;
            case "VIEW_BOOKS":
                return role == User.Role.ADMIN || role == User.Role.ASSISTANT || role == User.Role.lIBRARIAN;
            case "MANAGE_LOANS":
                return role == User.Role.ADMIN || role == User.Role.ASSISTANT || role == User.Role.lIBRARIAN;
            case "VIEW_REPORTS":
                return role == User.Role.ADMIN || role == User.Role.ASSISTANT;
            case "MANAGE_MEMBERS":
                return role == User.Role.ADMIN || role == User.Role.ASSISTANT;
            default:
                return false;
        }
    }
}