package service;

import dao.LoanDao;
import dao.impl.LoanDaoImpl;
import domain.Loan;
import errors.BadRequestException;
import errors.ConflictException;
import errors.NotFoundException;
import errors.ServiceException;

import java.util.List;

public class LoanService {
    /**
     * Procesa la devolución de un préstamo: actualiza el préstamo, calcula la multa y repone el stock.
     * Realiza la operación en una transacción JDBC.
     */
    public void processReturn(Loan loan) throws ServiceException {
        java.sql.Connection conn = null;
        try {
            conn = config.DatabaseConfig.getInstance().getConnection();
            conn.setAutoCommit(false);
            // Actualizar préstamo: fecha devolución y estado
            java.sql.Date returnDate = new java.sql.Date(System.currentTimeMillis());
            loan.setReturnDate(returnDate);
            loan.setStatus(domain.Loan.Status.RETURNED);
            // Calcular multa si corresponde
            long diasVencido = (returnDate.getTime() - loan.getDueDate().getTime()) / (1000 * 60 * 60 * 24);
            int multaPorDia = 1500; // Valor por defecto, puede leerse de config.properties
            if (diasVencido > 0) {
                loan.setFine(new java.math.BigDecimal(diasVencido * multaPorDia));
            } else {
                loan.setFine(java.math.BigDecimal.ZERO);
            }
            loanDao.update(loan, conn);
            // Reponer stock del libro
            loanDao.reponerStock(loan.getBookId(), conn);
            conn.commit();
        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (Exception ex) { /* log */ }
            }
            throw new ServiceException("Error procesando devolución de préstamo", e);
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (Exception ex) { /* log */ }
            }
        }
    }
    private final LoanDao loanDao;
    
    public LoanService() {
        this.loanDao = new LoanDaoImpl();
    }
    

    public Loan createLoan(Integer bookId, Integer memberId, java.sql.Date loanDate, java.sql.Date dueDate) throws ServiceException {
        try {
            if (bookId == null) {
                throw new BadRequestException("Book ID is required");
            }
            if (memberId == null) {
                throw new BadRequestException("Member ID is required");
            }
            Loan loan = new Loan();
            loan.setBookId(bookId);
            loan.setMemberId(memberId);
            loan.setLoanDate(loanDate);
            loan.setDueDate(dueDate);
            loan.setStatus(Loan.Status.ACTIVE);
            loan.setFine(java.math.BigDecimal.ZERO);
            loan.setCreatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
            loanDao.save(loan);
            return loan;
        } catch (Exception e) {
            throw new ServiceException("Error creating loan", e);
        }
    }
    

    public Loan updateLoan(Loan loan) throws ServiceException {
        try {
            if (loan.getId() == null) {
                throw new BadRequestException("Loan ID is required for update");
            }
            loanDao.update(loan);
            return loan;
        } catch (Exception e) {
            throw new ServiceException("Error updating loan", e);
        }
    }
    

    public void deleteLoan(Integer loanId) throws ServiceException {
        try {
            if (loanId == null) {
                throw new BadRequestException("Loan ID is required");
            }
            loanDao.delete(loanId);
        } catch (Exception e) {
            throw new ServiceException("Error deleting loan", e);
        }
    }
    

    public Loan findLoanById(Integer id) throws ServiceException {
        try {
            if (id == null) {
                throw new BadRequestException("Loan ID is required");
            }
            Loan loan = loanDao.findById(id);
            if (loan == null) {
                throw new NotFoundException("Loan not found");
            }
            return loan;
        } catch (Exception e) {
            throw new ServiceException("Error finding loan by ID", e);
        }
    }
    

    public List<Loan> findAllLoans() throws ServiceException {
        try {
            return loanDao.findAll();
        } catch (Exception e) {
            throw new ServiceException("Error finding all loans", e);
        }
    }
    

    public List<Loan> findLoansByMemberId(Integer memberId) throws ServiceException {
        try {
            if (memberId == null) {
                throw new BadRequestException("Member ID is required");
            }
            return loanDao.findByMemberId(memberId);
        } catch (Exception e) {
            throw new ServiceException("Error finding loans by memberId", e);
        }
    }
    

    public List<Loan> findLoansByBookId(Integer bookId) throws ServiceException {
        try {
            if (bookId == null) {
                throw new BadRequestException("Book ID is required");
            }
            return loanDao.findByBookId(bookId);
        } catch (Exception e) {
            throw new ServiceException("Error finding loans by bookId", e);
        }
    }
    

    public List<Loan> findActiveLoans() throws ServiceException {
        try {
            return loanDao.findActiveLoans();
        } catch (Exception e) {
            throw new ServiceException("Error finding active loans", e);
        }
    }
    

    public List<Loan> findOverdueLoans() throws ServiceException {
        try {
            return loanDao.findOverdueLoans();
        } catch (Exception e) {
            throw new ServiceException("Error finding overdue loans", e);
        }
    }
    

    public List<Loan> findLoansByDateRange(java.sql.Date startDate, java.sql.Date endDate) throws ServiceException {
        try {
            return loanDao.findLoansByDateRange(startDate, endDate);
        } catch (Exception e) {
            throw new ServiceException("Error finding loans by date range", e);
        }
    }
    

    public List<Loan> findActiveLoansByMemberId(Integer memberId) throws ServiceException {
        try {
            if (memberId == null) {
                throw new BadRequestException("Member ID is required");
            }
            return loanDao.findActiveLoansByMemberId(memberId);
        } catch (Exception e) {
            throw new ServiceException("Error finding active loans by memberId", e);
        }
    }
    

    public boolean hasActiveLoan(Integer bookId, Integer memberId) throws ServiceException {
        try {
            if (bookId == null || memberId == null) {
                throw new BadRequestException("Book ID and Member ID are required");
            }
            return loanDao.hasActiveLoan(bookId, memberId);
        } catch (Exception e) {
            throw new ServiceException("Error checking active loan", e);
        }
    }
}
