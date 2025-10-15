package dao.impl;

import config.DatabaseConfig;
import dao.LoanDao;
import domain.Loan;
import errors.DataAccessException;
import util.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LoanDaoImpl implements LoanDao {
    @Override
    public void update(Loan loan, java.sql.Connection conn) throws errors.DataAccessException {
        String sql = "UPDATE loans SET book_id = ?, member_id = ?, loan_date = ?, due_date = ?, return_date = ?, status = ?, fine = ?, created_at = ? WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, loan.getBookId());
            stmt.setInt(2, loan.getMemberId());
            stmt.setDate(3, loan.getLoanDate());
            stmt.setDate(4, loan.getDueDate());
            stmt.setDate(5, loan.getReturnDate());
            stmt.setString(6, loan.getStatus().name());
            stmt.setBigDecimal(7, loan.getFine());
            stmt.setTimestamp(8, loan.getCreatedAt());
            stmt.setInt(9, loan.getId());
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new errors.DataAccessException("Loan not found for update: " + loan.getId());
            }
        } catch (java.sql.SQLException e) {
            throw new errors.DataAccessException("Error updating loan", e);
        }
    }

    @Override
    public void reponerStock(Integer bookId, java.sql.Connection conn) throws errors.DataAccessException {
    String sql = "UPDATE books SET available_copies = available_copies + 1 WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, bookId);
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new errors.DataAccessException("Book not found for stock update: " + bookId);
            }
        } catch (java.sql.SQLException e) {
            throw new errors.DataAccessException("Error updating book stock", e);
        }
    }
    @Override
    public void save(Loan loan) throws DataAccessException {
        String sql = "INSERT INTO loans (book_id, member_id, loan_date, due_date, status, fine, created_at, return_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, loan.getBookId());
            stmt.setInt(2, loan.getMemberId());
            stmt.setDate(3, loan.getLoanDate());
            stmt.setDate(4, loan.getDueDate());
            stmt.setString(5, loan.getStatus().name());
            stmt.setBigDecimal(6, loan.getFine());
            stmt.setTimestamp(7, loan.getCreatedAt());
            stmt.setDate(8, loan.getReturnDate());
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DataAccessException("Creating loan failed, no rows affected");
            }
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    loan.setId(generatedKeys.getInt(1));
                } else {
                    throw new DataAccessException("Creating loan failed, no ID obtained");
                }
            }
            conn.commit();
            Logger.logInfo("Loan saved successfully: " + loan.getId());
        } catch (SQLException e) {
            Logger.logError("Error saving loan", e);
            throw new DataAccessException("Error saving loan", e);
        }
    }

    @Override
    public void update(Loan loan) throws DataAccessException {
        String sql = "UPDATE loans SET book_id = ?, member_id = ?, loan_date = ?, due_date = ?, return_date = ?, status = ?, fine = ?, created_at = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, loan.getBookId());
            stmt.setInt(2, loan.getMemberId());
            stmt.setDate(3, loan.getLoanDate());
            stmt.setDate(4, loan.getDueDate());
            stmt.setDate(5, loan.getReturnDate());
            stmt.setString(6, loan.getStatus().name());
            stmt.setBigDecimal(7, loan.getFine());
            stmt.setTimestamp(8, loan.getCreatedAt());
            stmt.setInt(9, loan.getId());
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DataAccessException("Loan not found for update: " + loan.getId());
            }
            conn.commit();
            Logger.logInfo("Loan updated successfully: " + loan.getId());
        } catch (SQLException e) {
            Logger.logError("Error updating loan: " + loan.getId(), e);
            throw new DataAccessException("Error updating loan", e);
        }
    }

    @Override
    public void delete(Integer id) throws DataAccessException {
        String sql = "DELETE FROM loans WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DataAccessException("Loan not found for deletion: " + id);
            }
            conn.commit();
            Logger.logInfo("Loan deleted successfully: " + id);
        } catch (SQLException e) {
            Logger.logError("Error deleting loan: " + id, e);
            throw new DataAccessException("Error deleting loan", e);
        }
    }

    @Override
    public Loan findById(Integer id) throws DataAccessException {
        String sql = "SELECT * FROM loans WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToLoan(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            Logger.logError("Error finding loan by ID: " + id, e);
            throw new DataAccessException("Error finding loan by ID", e);
        }
    }

    @Override
    public List<Loan> findAll() throws DataAccessException {
        String sql = "SELECT * FROM loans ORDER BY loan_date DESC";
        List<Loan> loans = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                loans.add(mapResultSetToLoan(rs));
            }
        } catch (SQLException e) {
            Logger.logError("Error finding all loans", e);
            throw new DataAccessException("Error finding all loans", e);
        }
        return loans;
    }

    @Override
    public List<Loan> findByMemberId(Integer memberId) throws DataAccessException {
        String sql = "SELECT * FROM loans WHERE member_id = ? ORDER BY loan_date DESC";
        List<Loan> loans = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, memberId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    loans.add(mapResultSetToLoan(rs));
                }
            }
        } catch (SQLException e) {
            Logger.logError("Error finding loans by memberId: " + memberId, e);
            throw new DataAccessException("Error finding loans by memberId", e);
        }
        return loans;
    }

    @Override
    public List<Loan> findByBookId(Integer bookId) throws DataAccessException {
        String sql = "SELECT * FROM loans WHERE book_id = ? ORDER BY loan_date DESC";
        List<Loan> loans = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, bookId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    loans.add(mapResultSetToLoan(rs));
                }
            }
        } catch (SQLException e) {
            Logger.logError("Error finding loans by bookId: " + bookId, e);
            throw new DataAccessException("Error finding loans by bookId", e);
        }
        return loans;
    }

    @Override
    public List<Loan> findActiveLoans() throws DataAccessException {
        String sql = "SELECT * FROM loans WHERE status = 'ACTIVE' ORDER BY loan_date DESC";
        List<Loan> loans = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                loans.add(mapResultSetToLoan(rs));
            }
        } catch (SQLException e) {
            Logger.logError("Error finding active loans", e);
            throw new DataAccessException("Error finding active loans", e);
        }
        return loans;
    }

    @Override
    public List<Loan> findOverdueLoans() throws DataAccessException {
        String sql = "SELECT * FROM loans WHERE status = 'OVERDUE' ORDER BY loan_date DESC";
        List<Loan> loans = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                loans.add(mapResultSetToLoan(rs));
            }
        } catch (SQLException e) {
            Logger.logError("Error finding overdue loans", e);
            throw new DataAccessException("Error finding overdue loans", e);
        }
        return loans;
    }

    @Override
    public List<Loan> findLoansByDateRange(Date startDate, Date endDate) throws DataAccessException {
        String sql = "SELECT * FROM loans WHERE loan_date BETWEEN ? AND ? ORDER BY loan_date DESC";
        List<Loan> loans = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDate(1, startDate);
            stmt.setDate(2, endDate);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    loans.add(mapResultSetToLoan(rs));
                }
            }
        } catch (SQLException e) {
            Logger.logError("Error finding loans by date range", e);
            throw new DataAccessException("Error finding loans by date range", e);
        }
        return loans;
    }

    @Override
    public List<Loan> findActiveLoansByMemberId(Integer memberId) throws DataAccessException {
        String sql = "SELECT * FROM loans WHERE member_id = ? AND status = 'ACTIVE' ORDER BY loan_date DESC";
        List<Loan> loans = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, memberId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    loans.add(mapResultSetToLoan(rs));
                }
            }
        } catch (SQLException e) {
            Logger.logError("Error finding active loans by memberId: " + memberId, e);
            throw new DataAccessException("Error finding active loans by memberId", e);
        }
        return loans;
    }

    @Override
    public boolean hasActiveLoan(Integer bookId, Integer memberId) throws DataAccessException {
        String sql = "SELECT COUNT(*) FROM loans WHERE book_id = ? AND member_id = ? AND status = 'ACTIVE'";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, bookId);
            stmt.setInt(2, memberId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
                return false;
            }
        } catch (SQLException e) {
            Logger.logError("Error checking active loan for book/member", e);
            throw new DataAccessException("Error checking active loan for book/member", e);
        }
    }

    private Loan mapResultSetToLoan(ResultSet rs) throws SQLException {
        Loan loan = new Loan();
        loan.setId(rs.getInt("id"));
        loan.setMemberId(rs.getInt("member_id"));
        loan.setBookId(rs.getInt("book_id"));
        loan.setLoanDate(rs.getDate("loan_date"));
        loan.setDueDate(rs.getDate("due_date"));
        loan.setReturnDate(rs.getDate("return_date"));
        loan.setFine(rs.getBigDecimal("fine"));
        loan.setStatus(Loan.Status.valueOf(rs.getString("status")));
        loan.setCreatedAt(rs.getTimestamp("created_at"));
        return loan;
    }
}