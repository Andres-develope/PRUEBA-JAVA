

package domain;

import java.sql.Timestamp;

public class Member {
    public enum Status {
        ACTIVE, INACTIVE
    }

    private Integer id;
    private String name;
    private String email;
    private Status status;
    private Timestamp createdAt;

    public Member() {}

    public Member(Integer id, String name, String email, Status status, Timestamp createdAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public boolean isActive() { return status == Status.ACTIVE; }
}
// ...existing code...