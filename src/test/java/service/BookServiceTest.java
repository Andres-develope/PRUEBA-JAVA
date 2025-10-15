package service;

import domain.Book;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookServiceTest {
    @Test
    void testValidacionStock() {
        Book book = new Book();
        book.setTotalCopies(5);
        book.setAvailableCopies(2);
        assertTrue(book.getAvailableCopies() > 0);
    }

    @Test
    void testValidacionISBN() {
        Book book = new Book();
        book.setIsbn("978-0134685991");
        assertTrue(book.getIsbn().matches("\\d{3}-\\d{10}"));
    }

    @Test
    void testISBNInvalido() {
        Book book = new Book();
        book.setIsbn("12345");
        assertThrows(AssertionError.class, () -> {
            assertTrue(book.getIsbn().matches("\\d{3}-\\d{10}"));
        });
    }
}
