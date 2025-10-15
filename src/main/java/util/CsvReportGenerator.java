package util;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import domain.Book;
import domain.Loan;

public class CsvReportGenerator {
    public static void exportBooks(List<Book> books, String filePath) throws IOException {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write("id,isbn,title,author,category,totalCopies,availableCopies,referencePrice,isActive,createdAt\n");
            for (Book book : books) {
                writer.write(book.getId() + "," +
                             book.getIsbn() + "," +
                             book.getTitle() + "," +
                             book.getAuthor() + "," +
                             book.getCategory() + "," +
                             book.getTotalCopies() + "," +
                             book.getAvailableCopies() + "," +
                             book.getReferencePrice() + "," +
                             book.getIsActive() + "," +
                             book.getCreatedAt() + "\n");
            }
        }
    }

    public static void exportOverdueLoans(List<Loan> loans, String filePath) throws IOException {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write("id,memberId,bookId,loanDate,dueDate,returnDate,fine,status,createdAt\n");
            for (Loan loan : loans) {
                if (loan.getStatus() == Loan.Status.OVERDUE) {
                    writer.write(loan.getId() + "," +
                                 loan.getMemberId() + "," +
                                 loan.getBookId() + "," +
                                 loan.getLoanDate() + "," +
                                 loan.getDueDate() + "," +
                                 loan.getReturnDate() + "," +
                                 loan.getFine() + "," +
                                 loan.getStatus() + "," +
                                 loan.getCreatedAt() + "\n");
                }
            }
        }
    }
}
