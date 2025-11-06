package controller;

import domain.Book;
import domain.SessionContext;
import errors.*;
import service.BookService;

import java.util.HashMap;
import java.util.List;

public class BookController {
    
    private final BookService bookService;
    
    public BookController() {
        this.bookService = new BookService();
    }
    
    public HashMap<String, String> createBook(String isbn, String title, String author, String category, int totalCopies, int availableCopies) {
        HashMap<String, String> response = new HashMap<>();
        try {

            SessionContext sessionContext = SessionContext.getInstance();
            if (sessionContext.hasPermission("CREATE_BOOKS")){
                throw new UnauthorizedException("Error de permiso al crear");
            }
            if (isbn == null || isbn.trim().isEmpty()) {
                throw new BadRequestException("ISBN no puede estar vacío");
            }
            if (title == null || title.trim().isEmpty()) {
                throw new BadRequestException("El título no puede estar vacío");
            }
            if (author == null || author.trim().isEmpty()) {
                throw new BadRequestException("El autor no puede estar vacío");
            }
            if (category == null || category.trim().isEmpty()) {
                throw new BadRequestException("La categoría no puede estar vacía");
            }
            if (totalCopies < 0) {
                throw new BadRequestException("Las copias totales no pueden ser negativas");
            }
            if (availableCopies < 0 || availableCopies > totalCopies) {
                throw new BadRequestException("Las copias disponibles deben ser entre 0 y el total");
            }
            Book book = new Book();
            book.setIsbn(isbn);
            book.setTitle(title);
            book.setAuthor(author);
            book.setCategory(category);
            book.setTotalCopies(totalCopies);
            book.setAvailableCopies(availableCopies);
            Book savedBook = bookService.saveBook(book);
            response.put("message", "Libro creado exitosamente con ID: " + savedBook.getId());
            response.put("status", "201");
            return response;
        } catch (BadRequestException e) {
            response.put("message", e.getMessage());
            response.put("status", "400");
            return response;
        } catch (ConflictException e) {
            response.put("message", e.getMessage());
            response.put("status", "409");
            return response;
        } catch (ServiceException e) {
            response.put("message", "Error interno del servidor: " + e.getMessage());
            response.put("status", "500");
            return response;
        }
    }
    
    public HashMap<String, String> updateBook(Integer id, String isbn, String title, String author, String category, Integer totalCopies, Integer availableCopies) {
        HashMap<String, String> response = new HashMap<>();
        try {

            SessionContext sessionContext = SessionContext.getInstance();
            if (sessionContext.hasPermission("UPDATE_BOOKS")){
                throw new UnauthorizedException("Error de permiso al actualizar");
            }

            if (id == null || id <= 0) {
                throw new BadRequestException("ID de libro inválido");
            }
            Book book = bookService.findBookById(id);
            if (isbn != null && !isbn.trim().isEmpty()) {
                book.setIsbn(isbn);
            }
            if (title != null && !title.trim().isEmpty()) {
                book.setTitle(title);
            }
            if (author != null && !author.trim().isEmpty()) {
                book.setAuthor(author);
            }
            if (category != null && !category.trim().isEmpty()) {
                book.setCategory(category);
            }
            if (totalCopies != null && totalCopies >= 0) {
                book.setTotalCopies(totalCopies);
            }
            if (availableCopies != null && availableCopies >= 0 && availableCopies <= book.getTotalCopies()) {
                book.setAvailableCopies(availableCopies);
            }
            bookService.updateBook(book);
            response.put("message", "Libro actualizado exitosamente");
            response.put("status", "200");
            return response;
        } catch (BadRequestException e) {
            response.put("message", e.getMessage());
            response.put("status", "400");
            return response;
        } catch (ConflictException e) {
            response.put("message", e.getMessage());
            response.put("status", "409");
            return response;
        } catch (ServiceException e) {
            response.put("message", "Error interno del servidor: " + e.getMessage());
            response.put("status", "500");
            return response;
        }
    }
    
    public HashMap<String, String> deleteBook(Integer id) {
        HashMap<String, String> response = new HashMap<>();
        try {

            SessionContext sessionContext = SessionContext.getInstance();
            if (sessionContext.hasPermission("DELETE_BOOKS")){
                throw new UnauthorizedException("Error de permiso al Eliminar");
            }

            if (id == null || id <= 0) {
                throw new BadRequestException("ID de libro inválido");
            }
            
            bookService.deleteBook(id);
            
            response.put("message", "Libro eliminado exitosamente");
            response.put("status", "200");
            return response;
            
        } catch (BadRequestException e) {
            response.put("message", e.getMessage());
            response.put("status", "400");
            return response;
        } catch (NotFoundException e) {
            response.put("message", e.getMessage());
            response.put("status", "404");
            return response;
        } catch (ServiceException e) {
            response.put("message", "Error interno del servidor: " + e.getMessage());
            response.put("status", "500");
            return response;
        }
    }
    
    public HashMap<String, String> getBookById(Integer id) {
        HashMap<String, String> response = new HashMap<>();
        try {
            if (id == null || id <= 0) {
                throw new BadRequestException("ID de libro inválido");
            }
            
            Book book = bookService.findBookById(id);
            
            response.put("message", "Libro encontrado:\n" + bookToString(book));
            response.put("status", "200");
            return response;
            
        } catch (BadRequestException e) {
            response.put("message", e.getMessage());
            response.put("status", "400");
            return response;
        } catch (NotFoundException e) {
            response.put("message", e.getMessage());
            response.put("status", "404");
            return response;
        } catch (ServiceException e) {
            response.put("message", "Error interno del servidor: " + e.getMessage());
            response.put("status", "500");
            return response;
        }
    }
    
    public HashMap<String, String> getAllBooks() {
        HashMap<String, String> response = new HashMap<>();
        try {
            List<Book> books = bookService.findAllBooks();
            
            if (books.isEmpty()) {
                throw new NotFoundException("No se encontraron libros");
            }
            
            StringBuilder message = new StringBuilder("Libros encontrados:\n\n");
            for (Book book : books) {
                message.append(bookToString(book)).append("\n---\n");
            }
            
            response.put("message", message.toString());
            response.put("status", "200");
            return response;
            
        } catch (NotFoundException e) {
            response.put("message", e.getMessage());
            response.put("status", "404");
            return response;
        } catch (ServiceException e) {
            response.put("message", "Error interno del servidor: " + e.getMessage());
            response.put("status", "500");
            return response;
        }
    }
    
    public HashMap<String, String> searchBooksByTitle(String title) {
        HashMap<String, String> response = new HashMap<>();
        try {
            if (title == null || title.trim().isEmpty()) {
                throw new BadRequestException("El título no puede estar vacío");
            }
            
            List<Book> books = bookService.findBooksByTitle(title);
            
            if (books.isEmpty()) {
                throw new NotFoundException("No se encontraron libros con el título: " + title);
            }
            
            StringBuilder message = new StringBuilder("Libros encontrados:\n\n");
            for (Book book : books) {
                message.append(bookToString(book)).append("\n---\n");
            }
            
            response.put("message", message.toString());
            response.put("status", "200");
            return response;
            
        } catch (BadRequestException e) {
            response.put("message", e.getMessage());
            response.put("status", "400");
            return response;
        } catch (NotFoundException e) {
            response.put("message", e.getMessage());
            response.put("status", "404");
            return response;
        } catch (ServiceException e) {
            response.put("message", "Error interno del servidor: " + e.getMessage());
            response.put("status", "500");
            return response;
        }
    }
    
    public HashMap<String, String> searchBooksByAuthor(String author) {
        HashMap<String, String> response = new HashMap<>();
        try {
            if (author == null || author.trim().isEmpty()) {
                throw new BadRequestException("El autor no puede estar vacío");
            }
            
            List<Book> books = bookService.findBooksByAuthor(author);
            
            if (books.isEmpty()) {
                throw new NotFoundException("No se encontraron libros del autor: " + author);
            }
            
            StringBuilder message = new StringBuilder("Libros encontrados:\n\n");
            for (Book book : books) {
                message.append(bookToString(book)).append("\n---\n");
            }
            
            response.put("message", message.toString());
            response.put("status", "200");
            return response;
            
        } catch (BadRequestException e) {
            response.put("message", e.getMessage());
            response.put("status", "400");
            return response;
        } catch (NotFoundException e) {
            response.put("message", e.getMessage());
            response.put("status", "404");
            return response;
        } catch (ServiceException e) {
            response.put("message", "Error interno del servidor: " + e.getMessage());
            response.put("status", "500");
            return response;
        }
    }
    
    public HashMap<String, String> getAvailableBooks() {
        HashMap<String, String> response = new HashMap<>();
        try {
            List<Book> books = bookService.findAvailableBooks();
            
            if (books.isEmpty()) {
                throw new NotFoundException("No se encontraron libros disponibles");
            }
            
            StringBuilder message = new StringBuilder("Libros disponibles:\n\n");
            for (Book book : books) {
                message.append(bookToString(book)).append("\n---\n");
            }
            
            response.put("message", message.toString());
            response.put("status", "200");
            return response;
            
        } catch (NotFoundException e) {
            response.put("message", e.getMessage());
            response.put("status", "404");
            return response;
        } catch (ServiceException e) {
            response.put("message", "Error interno del servidor: " + e.getMessage());
            response.put("status", "500");
            return response;
        }
    }
    
    private String bookToString(Book book) {
        return "ID: " + book.getId() + "\n" +
               "ISBN: " + book.getIsbn() + "\n" +
               "Título: " + book.getTitle() + "\n" +
               "Autor: " + book.getAuthor() + "\n" +
               "Categoría: " + book.getCategory() + "\n" +
               "Copias totales: " + book.getTotalCopies() + "\n" +
               "Copias disponibles: " + book.getAvailableCopies();
    }
}
