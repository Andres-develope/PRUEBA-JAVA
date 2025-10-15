package dao;

import domain.Book;
import errors.DataAccessException;
import java.util.List;

public interface BookDao {
    void save(Book book) throws DataAccessException;
    void update(Book book) throws DataAccessException;
    void delete(Integer id) throws DataAccessException;
    Book findById(Integer id) throws DataAccessException;
    Book findByIsbn(String isbn) throws DataAccessException;
    List<Book> findAll() throws DataAccessException;
    List<Book> findByTitle(String title) throws DataAccessException;
    List<Book> findByAuthor(String author) throws DataAccessException;
    List<Book> findByCategory(String category) throws DataAccessException;
    List<Book> findAvailableBooks() throws DataAccessException;
    void updateAvailableCopies(Integer bookId, int newAvailableCopies) throws DataAccessException;
}