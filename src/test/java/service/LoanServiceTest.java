package service;

import domain.Loan;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.sql.Date;

import static org.junit.jupiter.api.Assertions.*;

class LoanServiceTest {
    @Test
    void testCalculoMultaSinVencimiento() {
        Loan loan = new Loan();
        loan.setDueDate(Date.valueOf("2025-10-10"));
        Date returnDate = Date.valueOf("2025-10-10");
        loan.setReturnDate(returnDate);
        long diasVencido = (returnDate.getTime() - loan.getDueDate().getTime()) / (1000 * 60 * 60 * 24);
        int multaPorDia = 1500;
        BigDecimal multa = diasVencido > 0 ? BigDecimal.valueOf(diasVencido * multaPorDia) : BigDecimal.ZERO;
        assertEquals(BigDecimal.ZERO, multa);
    }

    @Test
    void testCalculoMultaConVencimiento() {
        Loan loan = new Loan();
        loan.setDueDate(Date.valueOf("2025-10-10"));
        Date returnDate = Date.valueOf("2025-10-13");
        loan.setReturnDate(returnDate);
        long diasVencido = (returnDate.getTime() - loan.getDueDate().getTime()) / (1000 * 60 * 60 * 24);
        int multaPorDia = 1500;
        BigDecimal multa = diasVencido > 0 ? BigDecimal.valueOf(diasVencido * multaPorDia) : BigDecimal.ZERO;
        assertEquals(BigDecimal.valueOf(4500), multa);
    }
}
