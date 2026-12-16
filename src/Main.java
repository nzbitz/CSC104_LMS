import data.Library;
import ui.LoginUI;
import ui.Theme;

import javax.swing.SwingUtilities;
import java.awt.Frame;

// Launches the Caraga State University Library Management System
public class Main {
    public static void main(String[] args) {
        Theme.setup();
        Library library = new Library();

        SwingUtilities.invokeLater(() -> {
            LoginUI login = new LoginUI(library);
            login.setVisible(true);
            login.setState(Frame.NORMAL);
            login.toFront();
            login.requestFocus();
        });
    }
}
