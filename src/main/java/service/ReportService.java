package service;

import dao.BookDao;
import dao.LoanDao;
import dao.MemberDao;
import dao.impl.BookDaoImpl;
import dao.impl.LoanDaoImpl;
import dao.impl.MemberDaoImpl;
import domain.Book;
import domain.Loan;
import domain.Member;
import errors.ServiceException;

import java.time.LocalDate;
import java.util.List;

public class ReportService {
    private final BookDao bookDao;
    private final LoanDao loanDao;
    private final MemberDao memberDao;
    
    public ReportService() {
        this.bookDao = new BookDaoImpl();
        this.loanDao = new LoanDaoImpl();
        this.memberDao = new MemberDaoImpl();
    }
    

    public String generateBookCatalogReport() throws ServiceException {
        try {
            List<Book> books = bookDao.findAll();
            String filePath = "libros_export.csv";
            util.CsvReportGenerator.exportBooks(books, filePath);
            util.AppLogger.info("Catálogo de libros exportado correctamente a " + filePath);
            return filePath;
        } catch (Exception e) {
            util.AppLogger.error("Error exportando catálogo de libros", e);
            throw new ServiceException("Error generating book catalog report", e);
        }
    }
    

    public String generateOverdueLoansReport() throws ServiceException {
        try {
            List<domain.Loan> loans = loanDao.findAll();
            String filePath = "prestamos_vencidos.csv";
            util.CsvReportGenerator.exportOverdueLoans(loans, filePath);
            util.AppLogger.info("Préstamos vencidos exportados correctamente a " + filePath);
            return filePath;
        } catch (Exception e) {
            util.AppLogger.error("Error exportando préstamos vencidos", e);
            throw new ServiceException("Error generating overdue loans report", e);
        }
    }
    

    public String generateMembersReport() throws ServiceException {
        try {
            memberDao.findAll();
            return "members_report.csv";
        } catch (Exception e) {
            throw new ServiceException("Error generating members report", e);
        }
    }
    

    public String generateLoansByDateRangeReport(java.sql.Date startDate, java.sql.Date endDate) throws ServiceException {
        try {
            loanDao.findLoansByDateRange(startDate, endDate);
            return "loans_by_date_report.csv";
        } catch (Exception e) {
            throw new ServiceException("Error generating loans by date range report", e);
        }
    }
    

    public String generateMemberActivityReport(Integer memberId) throws ServiceException {
        try {
            loanDao.findByMemberId(memberId);
            return "member_activity_report.csv";
        } catch (Exception e) {
            throw new ServiceException("Error generating member activity report", e);
        }
    }
    

    public List<Book> getMostBorrowedBooks(int limit) throws ServiceException {
        try {
            return bookDao.findAll(); // Simplified - would need complex query for actual most borrowed
        } catch (Exception e) {
            throw new ServiceException("Error getting most borrowed books", e);
        }
    }
    

    public List<Member> getMostActiveMembers(int limit) throws ServiceException {
        try {
            return memberDao.findActiveMembers(); // Simplified - would need complex query for actual most active
        } catch (Exception e) {
            throw new ServiceException("Error getting most active members", e);
        }
    }
    

    public int getTotalActiveLoans() throws ServiceException {
        try {
            return loanDao.findActiveLoans().size();
        } catch (Exception e) {
            throw new ServiceException("Error getting total active loans", e);
        }
    }
    

    public int getTotalOverdueLoans() throws ServiceException {
        try {
            return loanDao.findOverdueLoans().size();
        } catch (Exception e) {
            throw new ServiceException("Error getting total overdue loans", e);
        }
    }
    

    public double getTotalFinesAmount() throws ServiceException {
        try {
            List<Loan> allLoans = loanDao.findAll();
            return allLoans.stream()
                    .mapToDouble(loan -> loan.getFine().doubleValue())
                    .sum();
        } catch (Exception e) {
            throw new ServiceException("Error getting total fines amount", e);
        }
    }
}
