

package domain;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;

public class Loan {
    public enum Status {
        ACTIVE, RETURNED, OVERDUE
    }

    private Integer id;
    private Integer memberId;
    private Integer bookId;
    private Date loanDate;
    private Date dueDate;
    private Date returnDate;
    private BigDecimal fine;
    private Status status;
    private Timestamp createdAt;

    public Loan() {}

    public Loan(Integer id, Integer memberId, Integer bookId, Date loanDate, Date dueDate,
                Date returnDate, BigDecimal fine, Status status, Timestamp createdAt) {
        this.id = id;
        this.memberId = memberId;
        this.bookId = bookId;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.fine = fine;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getMemberId() { return memberId; }
    public void setMemberId(Integer memberId) { this.memberId = memberId; }

    public Integer getBookId() { return bookId; }
    public void setBookId(Integer bookId) { this.bookId = bookId; }

    public Date getLoanDate() { return loanDate; }
    public void setLoanDate(Date loanDate) { this.loanDate = loanDate; }

    public Date getDueDate() { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }

    public Date getReturnDate() { return returnDate; }
    public void setReturnDate(Date returnDate) { this.returnDate = returnDate; }

    public BigDecimal getFine() { return fine; }
    public void setFine(BigDecimal fine) { this.fine = fine; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}