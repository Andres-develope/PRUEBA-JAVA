package view;

import controller.AuthController;
import javax.swing.JOptionPane;

public class AuthView {
	private final AuthController authController;

	public AuthView(AuthController authController) {
		this.authController = authController;
	}

	public boolean showLogin() {
	String username = JOptionPane.showInputDialog("Usuario:");
	String password = JOptionPane.showInputDialog("Contraseña:");
	java.util.HashMap<String, String> result = authController.login(username, password);
	JOptionPane.showMessageDialog(null, result.get("message"));
	return "200".equals(result.get("status"));
	}

	public void showLogout() {
		authController.logout();
		JOptionPane.showMessageDialog(null, "Sesión cerrada correctamente.");
	}
}
