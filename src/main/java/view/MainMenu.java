package view;

import domain.SessionContext;
import domain.User;
import javax.swing.JOptionPane;
import controller.BookController;
import controller.LoanController;
import controller.MemberController;
import controller.ReportController;
import controller.AuthController;

public class MainMenu {
	private final BookView bookView;
	private final LoanView loanView;
	private final MemberView memberView;
	private final ReportView reportView;
	private final AuthView authView;
	private final SessionContext sessionContext;

	public MainMenu() {
		this.bookView = new BookView(new BookController());
		this.loanView = new LoanView(new LoanController());
		this.memberView = new MemberView(new MemberController());
		this.reportView = new ReportView(new ReportController());
		this.authView = new AuthView(new AuthController());
		this.sessionContext = SessionContext.getInstance();
	}

	public void displayMainMenu() {
		while (!sessionContext.isLoggedIn()) {
			boolean loginSuccess = authView.showLogin();
			if (!loginSuccess) {
				System.exit(0);
			}
		}
		showMenuByRole();
	}

	private void showMenuByRole() {
		User currentUser = sessionContext.getCurrentUser();
		while (sessionContext.isLoggedIn()) {
			String userName = currentUser.getUsername();
			String userRole = currentUser.getRole().toString();
			if (sessionContext.isAdmin()) {
				showAdminMenu(userName, userRole);
			} else if (sessionContext.isLibrarian()) {
				showLibrarianMenu(userName, userRole);
			} else {
				showMemberMenu(userName, userRole);
			}
		}
		displayMainMenu();
	}

	private void showAdminMenu(String userName, String userRole) {
		String[] options = {
			"Gestión de Libros",
			"Gestión de Préstamos",
			"Gestión de Socios",
			"Reportes",
			"Cerrar Sesión",
			"Salir del Sistema"
		};
		int choice = JOptionPane.showOptionDialog(
			null,
			"Bienvenido a LibroNova\nUsuario: " + userName + " (" + userRole + ")\n\nMenú de Administrador",
			"LibroNova - Menú Principal",
			JOptionPane.DEFAULT_OPTION,
			JOptionPane.INFORMATION_MESSAGE,
			null,
			options,
			options[0]
		);
		handleMenuChoice(choice, 6);
	}

	private void showLibrarianMenu(String userName, String userRole) {
		String[] options = {
			"Gestion de Libros",
			"Gestión de Préstamos",
			"Cerrar Sesión",
			"Salir del Sistema"
		};
		int choice = JOptionPane.showOptionDialog(
			null,
			"Bienvenido a LibroNova\nUsuario: " + userName + " (" + userRole + ")\n\nMenú de Cliente",
			"LibroNova - Menú Principal",
			JOptionPane.DEFAULT_OPTION,
			JOptionPane.INFORMATION_MESSAGE,
			null,
			options,
			options[0]
		);
		handleLibrarianMenuChoice(choice);
	}

	private void showMemberMenu(String userName, String userRole) {
		String[] options = {
			"Consultar Libros",
			"Gestion de Prestamos",
			"Cerrar Sesión",
			"Salir del Sistema"
		};
		int choice = JOptionPane.showOptionDialog(
			null,
			"Bienvenido a LibroNova\nUsuario: " + userName + " (" + userRole + ")\n\nMenú de Socio",
			"LibroNova - Menú Principal",
			JOptionPane.DEFAULT_OPTION,
			JOptionPane.INFORMATION_MESSAGE,
			null,
			options,
			options[0]
		);
		handleMemberMenuChoice(choice);
	}

	private void handleMenuChoice(int choice, int totalOptions) {
		switch (choice) {
			case 0:
				bookView.showMenu();
				break;
			case 1:
				loanView.showMenu();
				break;
			case 2:
				memberView.showMenu();
				break;
			case 3:
				reportView.showMenu();
				break;
			case 4:
				authView.showLogout();
				break;
			case 5:
			case JOptionPane.CLOSED_OPTION:
				confirmExit();
				break;
		}
	}

	private void handleMemberMenuChoice(int choice) {
		switch (choice) {
			case 0:
				bookView.showMenu();
				break;
			case 1:
				JOptionPane.showMessageDialog(
					null,
					"Funcionalidad de consulta de préstamos propios en desarrollo",
					"Mis Préstamos",
					JOptionPane.INFORMATION_MESSAGE
				);
				break;
			case 2:
				authView.showLogout();
				break;
			case 3:
			case JOptionPane.CLOSED_OPTION:
				confirmExit();
				break;
		}
	}

    private void handleLibrarianMenuChoice(int choice) {
        switch (choice) {
            case 0:
                bookView.ShowReadOnlyMenu();
                break;
            case 1:
                loanView.showMenu();
                break;
            case 2:
                authView.showLogout();
                break;
            case 3:
            case JOptionPane.CLOSED_OPTION:
                confirmExit();
                break;
        }
    }

	private void confirmExit() {
		int confirm = JOptionPane.showConfirmDialog(
			null,
			"¿Está seguro de que desea salir del sistema?",
			"Confirmar Salida",
			JOptionPane.YES_NO_OPTION
		);
		if (confirm == JOptionPane.YES_OPTION) {
			sessionContext.logout();
			JOptionPane.showMessageDialog(
				null,
				"Gracias por usar LibroNova",
				"Hasta Pronto",
				JOptionPane.INFORMATION_MESSAGE
			);
			System.exit(0);
		}
	}


}

