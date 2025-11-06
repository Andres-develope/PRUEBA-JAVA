package view;

import controller.BookController;
import java.util.HashMap;
import javax.swing.JOptionPane;

public class BookView {
    private final BookController bookController;

    public BookView(BookController bookController) {
        this.bookController = bookController;
    }

    public void showMenu() {
        String[] options = {"Crear libro", "Listar libros", "Buscar libro por ID", "Eliminar libro", "Salir"};
        while (true) {
            int choice = JOptionPane.showOptionDialog(
                null,
                "Menú de Libros",
                "Libros",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]
            );
            switch (choice) {
                case 0: createBook(); break;
                case 1: listBooks(); break;
                case 2: findBookById(); break;
                case 3: deleteBook(); break;
                case 4:
                case JOptionPane.CLOSED_OPTION: return;
            }
        }
    }

    private void createBook() {
        String isbn = JOptionPane.showInputDialog("ISBN:");
        String title = JOptionPane.showInputDialog("Título:");
        String author = JOptionPane.showInputDialog("Autor:");
        String category = JOptionPane.showInputDialog("Categoría:");
        String totalCopiesStr = JOptionPane.showInputDialog("Copias totales:");
        String availableCopiesStr = JOptionPane.showInputDialog("Copias disponibles:");

        int totalCopies = 0;
        int availableCopies = 0;
        try {
            totalCopies = Integer.parseInt(totalCopiesStr);
            availableCopies = Integer.parseInt(availableCopiesStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Las copias deben ser números válidos");
            return;
        }

        HashMap<String, String> result = bookController.createBook(isbn, title, author, category, totalCopies, availableCopies);
        JOptionPane.showMessageDialog(null, result.get("message"));
    }

    private void listBooks() {
        HashMap<String, String> result = bookController.getAllBooks();
        JOptionPane.showMessageDialog(null, result.get("message"));
    }

    private void findBookById() {
        String idStr = JOptionPane.showInputDialog("ID del libro:");
        int id = Integer.parseInt(idStr);
        HashMap<String, String> result = bookController.getBookById(id);
        JOptionPane.showMessageDialog(null, result.get("message"));
    }

    private void deleteBook() {
        String idStr = JOptionPane.showInputDialog("ID del libro a eliminar:");
        int id = Integer.parseInt(idStr);
        HashMap<String, String> result = bookController.deleteBook(id);
        JOptionPane.showMessageDialog(null, result.get("message"));
    }

    public void ShowReadOnlyMenu() {
        String [] opcion= {"Listar libros", "Mostrar Libros", "Salir"};
        while (true) {
            int choice= JOptionPane.showOptionDialog(
                    null,
                    "Menu libros",
                    "Libros",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    opcion,
                    opcion[0]
            );
            switch (choice) {
                case 0: listBooks(); break;
                case 1: findBookById(); break;
                case 2:
                case JOptionPane.CLOSED_OPTION: return;
            }
        }

    }
}
