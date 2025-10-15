package service;

import dao.BookDao;
import dao.impl.BookDaoImpl;
import domain.Book;
import errors.BadRequestException;
import errors.ConflictException;
import errors.NotFoundException;
import errors.ServiceException;
import util.Logger;

import java.util.List;

public class BookService {
    private final BookDao bookDao;
    
    public BookService() {
        this.bookDao = new BookDaoImpl();
    }
    

    public Book saveBook(Book book) throws ServiceException {
        try {
            validateBookData(book);
            bookDao.save(book);
            return book;
            
        } catch (Exception e) {
            throw new ServiceException("Error saving book", e);
        }
    }
    

    public Book updateBook(Book book) throws ServiceException {
        try {
            if (book.getId() == null) {
                throw new BadRequestException("Book ID is required for update");
            }
            
            validateBookData(book);
            bookDao.update(book);
            return book;
            
        } catch (Exception e) {
            throw new ServiceException("Error updating book", e);
        }
    }
    

    public void deleteBook(Integer bookId) throws ServiceException {
        try {
            if (bookId == null) {
                throw new BadRequestException("Book ID is required");
            }
            
            bookDao.delete(bookId);
            
        } catch (Exception e) {
            throw new ServiceException("Error deleting book", e);
        }
    }
    

    public Book findBookById(Integer id) throws ServiceException {
        try {
            if (id == null) {
                throw new BadRequestException("Book ID is required");
            }
            
            Book book = bookDao.findById(id);
            if (book == null) {
                throw new NotFoundException("Book not found");
            }
            
            return book;
            
        } catch (Exception e) {
            throw new ServiceException("Error finding book by ID", e);
        }
    }
    

    public Book findBookByIsbn(String isbn) throws ServiceException {
        try {
            if (isbn == null || isbn.trim().isEmpty()) {
                throw new BadRequestException("ISBN is required");
            }
            
            Book book = bookDao.findByIsbn(isbn.trim());
            if (book == null) {
                throw new NotFoundException("Book not found");
            }
            
            return book;
            
        } catch (Exception e) {
            throw new ServiceException("Error finding book by ISBN", e);
        }
    }
    

    public List<Book> findAllBooks() throws ServiceException {
        try {
            return bookDao.findAll();
        } catch (Exception e) {
            throw new ServiceException("Error finding all books", e);
        }
    }
    

    public List<Book> findBooksByTitle(String title) throws ServiceException {
        try {
            if (title == null || title.trim().isEmpty()) {
                throw new BadRequestException("Title is required");
            }
            return bookDao.findByTitle(title.trim());
        } catch (Exception e) {
            throw new ServiceException("Error finding books by title", e);
        }
    }
    

    public List<Book> findBooksByAuthor(String author) throws ServiceException {
        try {
            if (author == null || author.trim().isEmpty()) {
                throw new BadRequestException("Author is required");
            }
            return bookDao.findByAuthor(author.trim());
        } catch (Exception e) {
            throw new ServiceException("Error finding books by author", e);
        }
    }
    

    public List<Book> findBooksByCategory(String category) throws ServiceException {
        try {
            if (category == null || category.trim().isEmpty()) {
                throw new BadRequestException("Category is required");
            }
            return bookDao.findByCategory(category.trim());
        } catch (Exception e) {
            throw new ServiceException("Error finding books by category", e);
        }
    }
    

    public List<Book> findAvailableBooks() throws ServiceException {
        try {
            return bookDao.findAvailableBooks();
        } catch (Exception e) {
            throw new ServiceException("Error finding available books", e);
        }
    }
    

    public void updateAvailableCopies(Integer bookId, int newAvailableCopies) throws ServiceException {
        try {
            if (bookId == null) {
                throw new BadRequestException("Book ID is required");
            }
            bookDao.updateAvailableCopies(bookId, newAvailableCopies);
        } catch (Exception e) {
            throw new ServiceException("Error updating available copies", e);
        }
    }
    

    private void validateBookData(Book book) throws BadRequestException {
        if (book == null) {
            throw new BadRequestException("Book data is required");
        }
        if (book.getIsbn() == null || book.getIsbn().trim().isEmpty()) {
            throw new BadRequestException("ISBN is required");
        }
        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            throw new BadRequestException("Title is required");
        }
        if (book.getAuthor() == null || book.getAuthor().trim().isEmpty()) {
            throw new BadRequestException("Author is required");
        }
        if (book.getCategory() == null || book.getCategory().trim().isEmpty()) {
            throw new BadRequestException("Category is required");
        }
        if (book.getTotalCopies() == null || book.getTotalCopies() < 0) {
            throw new BadRequestException("Total copies must be zero or positive");
        }
        if (book.getAvailableCopies() == null || book.getAvailableCopies() < 0) {
            throw new BadRequestException("Available copies must be zero or positive");
        }
        if (book.getAvailableCopies() > book.getTotalCopies()) {
            throw new BadRequestException("Available copies cannot exceed total copies");
        }
    }
}
