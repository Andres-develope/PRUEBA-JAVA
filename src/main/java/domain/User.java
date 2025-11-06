
package domain;

import java.sql.Timestamp;

public class User {
    public enum Role {
        ADMIN, ASSISTANT, lIBRARIAN
    }

    public enum Status {
        ACTIVE, INACTIVE
    }

    private Integer id;
    private String username;
    private String password;
    private Role role;
    private Status status;
    private Timestamp createdAt;

    public User() {}

    public User(Integer id, String username, String password, Role role, Status status, Timestamp createdAt) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public boolean isActive() { return status == Status.ACTIVE; }
    public boolean isAdmin() { return role == Role.ADMIN; }
}