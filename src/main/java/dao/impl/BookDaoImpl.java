package dao.impl;

import config.DatabaseConfig;
import dao.BookDao;
import domain.Book;
import errors.DataAccessException;
import util.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookDaoImpl implements BookDao {
    @Override
    public void save(Book book) throws DataAccessException {
        String sql = "INSERT INTO books (isbn, title, author, category, total_copies, available_copies, reference_price, is_active, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, book.getIsbn());
            stmt.setString(2, book.getTitle());
            stmt.setString(3, book.getAuthor());
            stmt.setString(4, book.getCategory());
            stmt.setInt(5, book.getTotalCopies());
            stmt.setInt(6, book.getAvailableCopies());
            stmt.setBigDecimal(7, book.getReferencePrice());
            stmt.setBoolean(8, book.getIsActive() != null ? book.getIsActive() : true);
            stmt.setTimestamp(9, book.getCreatedAt() != null ? book.getCreatedAt() : new Timestamp(System.currentTimeMillis()));
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DataAccessException("Creating book failed, no rows affected");
            }
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    book.setId(generatedKeys.getInt(1));
                } else {
                    throw new DataAccessException("Creating book failed, no ID obtained");
                }
            }
            conn.commit();
            Logger.logInfo("Book saved successfully: " + book.getTitle());
        } catch (SQLException e) {
            Logger.logError("Error saving book: " + book.getTitle(), e);
            throw new DataAccessException("Error saving book", e);
        }
    }

    @Override
    public void update(Book book) throws DataAccessException {
        String sql = "UPDATE books SET isbn = ?, title = ?, author = ?, category = ?, total_copies = ?, available_copies = ?, reference_price = ?, is_active = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, book.getIsbn());
            stmt.setString(2, book.getTitle());
            stmt.setString(3, book.getAuthor());
            stmt.setString(4, book.getCategory());
            stmt.setInt(5, book.getTotalCopies());
            stmt.setInt(6, book.getAvailableCopies());
            stmt.setBigDecimal(7, book.getReferencePrice());
            stmt.setBoolean(8, book.getIsActive() != null ? book.getIsActive() : true);
            stmt.setInt(9, book.getId());
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DataAccessException("Book not found for update: " + book.getId());
            }
            conn.commit();
            Logger.logInfo("Book updated successfully: " + book.getTitle());
        } catch (SQLException e) {
            Logger.logError("Error updating book: " + book.getId(), e);
            throw new DataAccessException("Error updating book", e);
        }
    }

    @Override
    public void delete(Integer id) throws DataAccessException {
        String sql = "DELETE FROM books WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DataAccessException("Book not found for deletion: " + id);
            }
            conn.commit();
            Logger.logInfo("Book deleted successfully: " + id);
        } catch (SQLException e) {
            Logger.logError("Error deleting book: " + id, e);
            throw new DataAccessException("Error deleting book", e);
        }
    }

    @Override
    public Book findById(Integer id) throws DataAccessException {
        String sql = "SELECT * FROM books WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToBook(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            Logger.logError("Error finding book by ID: " + id, e);
            throw new DataAccessException("Error finding book by ID", e);
        }
    }

    @Override
    public Book findByIsbn(String isbn) throws DataAccessException {
        String sql = "SELECT * FROM books WHERE isbn = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, isbn);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToBook(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            Logger.logError("Error finding book by ISBN: " + isbn, e);
            throw new DataAccessException("Error finding book by ISBN", e);
        }
    }

    @Override
    public List<Book> findAll() throws DataAccessException {
        String sql = "SELECT * FROM books ORDER BY title";
        List<Book> books = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
        } catch (SQLException e) {
            Logger.logError("Error finding all books", e);
            throw new DataAccessException("Error finding all books", e);
        }
        return books;
    }

    @Override
    public List<Book> findByTitle(String title) throws DataAccessException {
        String sql = "SELECT * FROM books WHERE LOWER(title) LIKE LOWER(?) ORDER BY title";
        List<Book> books = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + title + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    books.add(mapResultSetToBook(rs));
                }
            }
        } catch (SQLException e) {
            Logger.logError("Error finding books by title: " + title, e);
            throw new DataAccessException("Error finding books by title", e);
        }
        return books;
    }

    @Override
    public List<Book> findByAuthor(String author) throws DataAccessException {
        String sql = "SELECT * FROM books WHERE LOWER(author) LIKE LOWER(?) ORDER BY title";
        List<Book> books = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + author + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    books.add(mapResultSetToBook(rs));
                }
            }
        } catch (SQLException e) {
            Logger.logError("Error finding books by author: " + author, e);
            throw new DataAccessException("Error finding books by author", e);
        }
        return books;
    }

    @Override
    public List<Book> findByCategory(String category) throws DataAccessException {
        String sql = "SELECT * FROM books WHERE LOWER(category) LIKE LOWER(?) ORDER BY title";
        List<Book> books = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + category + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    books.add(mapResultSetToBook(rs));
                }
            }
        } catch (SQLException e) {
            Logger.logError("Error finding books by category: " + category, e);
            throw new DataAccessException("Error finding books by category", e);
        }
        return books;
    }

    @Override
    public List<Book> findAvailableBooks() throws DataAccessException {
        String sql = "SELECT * FROM books WHERE available_copies > 0 AND is_active = true ORDER BY title";
        List<Book> books = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
        } catch (SQLException e) {
            Logger.logError("Error finding available books", e);
            throw new DataAccessException("Error finding available books", e);
        }
        return books;
    }

    @Override
    public void updateAvailableCopies(Integer bookId, int newAvailableCopies) throws DataAccessException {
        String sql = "UPDATE books SET available_copies = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, newAvailableCopies);
            stmt.setInt(2, bookId);
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DataAccessException("Book not found for updating available copies: " + bookId);
            }
            conn.commit();
            Logger.logInfo("Book available copies updated: " + bookId + " -> " + newAvailableCopies);
        } catch (SQLException e) {
            Logger.logError("Error updating available copies for book: " + bookId, e);
            throw new DataAccessException("Error updating available copies for book", e);
        }
    }

    private Book mapResultSetToBook(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setId(rs.getInt("id"));
        book.setIsbn(rs.getString("isbn"));
        book.setTitle(rs.getString("title"));
        book.setAuthor(rs.getString("author"));
        book.setCategory(rs.getString("category"));
        book.setTotalCopies(rs.getInt("total_copies"));
        book.setAvailableCopies(rs.getInt("available_copies"));
        book.setReferencePrice(rs.getBigDecimal("reference_price"));
        book.setIsActive(rs.getBoolean("is_active"));
        book.setCreatedAt(rs.getTimestamp("created_at"));
        return book;
    }
}