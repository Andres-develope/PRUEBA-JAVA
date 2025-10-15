package dao;

import domain.Loan;
import errors.DataAccessException;
import java.sql.Date;
import java.util.List;

public interface LoanDao {
    void update(Loan loan, java.sql.Connection conn) throws errors.DataAccessException;
    void reponerStock(Integer bookId, java.sql.Connection conn) throws errors.DataAccessException;
    void save(Loan loan) throws DataAccessException;
    void update(Loan loan) throws DataAccessException;
    void delete(Integer id) throws DataAccessException;
    Loan findById(Integer id) throws DataAccessException;
    List<Loan> findAll() throws DataAccessException;
    List<Loan> findByMemberId(Integer memberId) throws DataAccessException;
    List<Loan> findByBookId(Integer bookId) throws DataAccessException;
    List<Loan> findActiveLoans() throws DataAccessException;
    List<Loan> findOverdueLoans() throws DataAccessException;
    List<Loan> findLoansByDateRange(Date startDate, Date endDate) throws DataAccessException;
    List<Loan> findActiveLoansByMemberId(Integer memberId) throws DataAccessException;
    boolean hasActiveLoan(Integer bookId, Integer memberId) throws DataAccessException;
}