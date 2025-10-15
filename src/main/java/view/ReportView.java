
package view;

import controller.ReportController;
import java.util.HashMap;
import javax.swing.JOptionPane;

public class ReportView {
    private final ReportController reportController;

    public ReportView(ReportController reportController) {
        this.reportController = reportController;
    }

    public void showMenu() {
        String[] options = {"Reporte de libros", "Reporte de préstamos vencidos", "Reporte de socios", "Salir"};
        while (true) {
            int choice = JOptionPane.showOptionDialog(
                    null,
                    "Menú de Reportes",
                    "Reportes",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    options,
                    options[0]
            );
            switch (choice) {
                case 0: bookReport(); break;
                case 1: loanReport(); break;
                case 2: memberReport(); break;
                case 3:
                case JOptionPane.CLOSED_OPTION: return;
            }
        }
    }

    private void bookReport() {
        HashMap<String, String> result = reportController.generateBookCatalogReport();
        JOptionPane.showMessageDialog(null, result.get("message"));
    }

    private void loanReport() {
        HashMap<String, String> result = reportController.generateOverdueLoansReport();
        JOptionPane.showMessageDialog(null, result.get("message"));
    }

    private void memberReport() {
        HashMap<String, String> result = reportController.generateMembersReport();
        JOptionPane.showMessageDialog(null, result.get("message"));
    }


}
