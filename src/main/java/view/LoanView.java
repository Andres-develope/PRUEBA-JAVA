package view;

import controller.LoanController;
import java.util.HashMap;
import javax.swing.JOptionPane;

public class LoanView {
    private final LoanController loanController;

    public LoanView(LoanController loanController) {
        this.loanController = loanController;
    }

    public void showMenu() {
        String[] options = {"Registrar préstamo", "Devolver préstamo", "Listar préstamos", "Salir"};
        while (true) {
            int choice = JOptionPane.showOptionDialog(
                null,
                "Menú de Préstamos",
                "Préstamos",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]
            );
            switch (choice) {
                case 0: createLoan(); break;
                case 1: returnLoan(); break;
                case 2: listLoans(); break;
                case 3:
                case JOptionPane.CLOSED_OPTION: return;
            }
        }
    }

    private void createLoan() {
        String memberIdStr = JOptionPane.showInputDialog("ID del socio:");
        String bookIdStr = JOptionPane.showInputDialog("ID del libro:");
        int memberId = Integer.parseInt(memberIdStr);
        int bookId = Integer.parseInt(bookIdStr);
        HashMap<String, String> result = loanController.createLoan(memberId, bookId);
        JOptionPane.showMessageDialog(null, result.get("message"));
    }

    private void returnLoan() {
        String loanIdStr = JOptionPane.showInputDialog("ID del préstamo a devolver:");
        int loanId = Integer.parseInt(loanIdStr);
        HashMap<String, String> result = loanController.returnLoan(loanId);
        JOptionPane.showMessageDialog(null, result.get("message"));
    }

    private void listLoans() {
        HashMap<String, String> result = loanController.getAllLoans();
        JOptionPane.showMessageDialog(null, result.get("message"));
    }
}
