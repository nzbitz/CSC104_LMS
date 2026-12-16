import data.Library;
import model.Admin;
import ui.AdminUI;
import ui.LoginUI;
import ui.Theme;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class PreviewTest {
    public static void main(String[] args) throws Exception {
        Theme.setup();
        Library lib = new Library();
        String outDir = "C:\\Users\\Nicole\\.gemini\\antigravity\\brain\\b75d7cc0-3fda-4913-9803-788d76584330\\scratch";
        new File(outDir).mkdirs();

        SwingUtilities.invokeAndWait(() -> {
            try {
                LoginUI login = new LoginUI(lib);
                render(login, outDir + "\\fig1_login.png");
                login.dispose();

                Admin alice = (Admin) lib.authenticate("alice.garcia", "admin123");
                AdminUI aui = new AdminUI(lib, alice);
                aui.showPage("DASH");
                render(aui, outDir + "\\fig2_admin_dashboard.png");
                aui.showPage("CAT");
                render(aui, outDir + "\\fig3_admin_catalog.png");
                aui.showPage("BOR");
                render(aui, outDir + "\\fig4_admin_borrowed.png");
                aui.dispose();

            } catch (Exception ex) {
                ex.printStackTrace();
                System.exit(1);
            }
        });
        System.out.println("ALL 4 PREVIEWS RENDERED");
        System.exit(0);
    }

    private static void render(JFrame frame, String path) throws Exception {
        frame.addNotify();
        Dimension sz = frame.getPreferredSize();
        frame.setSize(sz);
        frame.validate();
        Container cp = frame.getContentPane();
        cp.setSize(sz);
        layoutAll(cp);
        BufferedImage img = new BufferedImage(cp.getWidth(), cp.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        cp.printAll(g2);
        g2.dispose();
        ImageIO.write(img, "png", new File(path));
    }

    private static void layoutAll(Container c) {
        c.doLayout();
        for (Component child : c.getComponents()) {
            if (child instanceof Container) layoutAll((Container) child);
        }
    }
}
