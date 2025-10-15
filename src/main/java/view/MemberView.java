package view;

import controller.MemberController;
import java.util.HashMap;
import javax.swing.JOptionPane;

public class MemberView {
    private final MemberController memberController;

    public MemberView(MemberController memberController) {
        this.memberController = memberController;
    }

    public void showMenu() {
        String[] options = {"Registrar socio", "Actualizar socio", "Eliminar socio", "Listar socios", "Salir"};
        while (true) {
            int choice = JOptionPane.showOptionDialog(
                null,
                "Menú de Socios",
                "Socios",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                options,
                options[0]
            );
            switch (choice) {
                case 0: createMember(); break;
                case 1: updateMember(); break;
                case 2: deleteMember(); break;
                case 3: listMembers(); break;
                case 4:
                case JOptionPane.CLOSED_OPTION: return;
            }
        }
    }

    private void createMember() {
    String name = JOptionPane.showInputDialog("Nombre:");
    String email = JOptionPane.showInputDialog("Email:");
    String status = JOptionPane.showInputDialog("Estado (ACTIVE/INACTIVE):", "ACTIVE");
    HashMap<String, String> result = memberController.createMember(name, email, status);
    JOptionPane.showMessageDialog(null, result.get("message"));
    }

    private void updateMember() {
    String idStr = JOptionPane.showInputDialog("ID del socio a actualizar:");
    int id = Integer.parseInt(idStr);
    String name = JOptionPane.showInputDialog("Nuevo nombre:");
    String email = JOptionPane.showInputDialog("Nuevo email:");
    String status = JOptionPane.showInputDialog("Nuevo estado (ACTIVE/INACTIVE):", "ACTIVE");
    HashMap<String, String> result = memberController.updateMember(id, name, email, status);
    JOptionPane.showMessageDialog(null, result.get("message"));
    }

    private void deleteMember() {
        String idStr = JOptionPane.showInputDialog("ID del socio a eliminar:");
        int id = Integer.parseInt(idStr);
        HashMap<String, String> result = memberController.deleteMember(id);
        JOptionPane.showMessageDialog(null, result.get("message"));
    }

    private void listMembers() {
        HashMap<String, String> result = memberController.getAllMembers();
        JOptionPane.showMessageDialog(null, result.get("message"));
    }
}
