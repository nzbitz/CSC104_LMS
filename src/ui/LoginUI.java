package ui;

import data.Library;
import model.Admin;
import model.Librarian;
import model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;

// Figure 1. LMS Login Page (staff only: Librarian or Admin; students transact at the library desk)
public class LoginUI extends JFrame {
    private final Library library;
    private final Theme.IconField userField;
    private final Theme.IconField passField;
    private final JLabel errorLbl;
    private final JLabel titleLbl;
    private final JLabel subLbl;

    public LoginUI(Library library) {
        super("Caraga State University - Library Management System");
        this.library = library;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.FOREST);
        root.setPreferredSize(new Dimension(1020, 585));

        // Left Deep Green CSU Hero Panel
        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.setBorder(new EmptyBorder(0, 56, 62, 40));

        JPanel heroText = new JPanel();
        heroText.setLayout(new BoxLayout(heroText, BoxLayout.Y_AXIS));
        heroText.setOpaque(false);

        JLabel uniLbl = new JLabel("CARAGA STATE UNIVERSITY");
        uniLbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        uniLbl.setForeground(Theme.GOLD);
        uniLbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        uniLbl.setAlignmentX(LEFT_ALIGNMENT);

        JLabel mainTitle = new JLabel("Library Management System");
        mainTitle.setFont(new Font("Segoe UI", Font.BOLD, 30));
        mainTitle.setForeground(Color.WHITE);
        mainTitle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        mainTitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel desc = new JLabel("<html><div style='width:420px;line-height:1.45;'>"
                + "Manage the catalog, check books in and out, and keep the<br/>"
                + "collection up to date.</div></html>");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        desc.setForeground(new Color(209, 223, 214));
        desc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        desc.setAlignmentX(LEFT_ALIGNMENT);

        JPanel whiteBar = new JPanel();
        whiteBar.setBackground(new Color(226, 232, 228));
        whiteBar.setPreferredSize(new Dimension(38, 2));
        whiteBar.setMaximumSize(new Dimension(38, 2));
        whiteBar.setAlignmentX(LEFT_ALIGNMENT);

        heroText.add(uniLbl);
        heroText.add(Box.createVerticalStrut(4));
        heroText.add(mainTitle);
        heroText.add(Box.createVerticalStrut(8));
        heroText.add(desc);
        heroText.add(Box.createVerticalStrut(14));
        heroText.add(whiteBar);
        left.add(heroText, BorderLayout.SOUTH);

        // Right White Sheet with Rounded Left Corners
        JPanel rightSheet = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight(), r = 34;
                Path2D p = new Path2D.Double();
                p.moveTo(r, 0);
                p.lineTo(w, 0);
                p.lineTo(w, h);
                p.lineTo(r, h);
                p.quadTo(0, h, 0, h - r);
                p.lineTo(0, r);
                p.quadTo(0, 0, r, 0);
                p.closePath();
                g2.setColor(Color.WHITE);
                g2.fill(p);
                g2.dispose();
            }
        };
        rightSheet.setOpaque(false);
        rightSheet.setPreferredSize(new Dimension(435, 585));
        rightSheet.setBorder(new EmptyBorder(34, 46, 32, 46));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        ImageIcon seal = Theme.loadLogo(72, 96);
        JLabel logoLbl = seal != null ? new JLabel(seal) : new JLabel("CSU");
        logoLbl.setAlignmentX(CENTER_ALIGNMENT);

        titleLbl = new JLabel("Staff Login", SwingConstants.CENTER);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLbl.setForeground(Theme.TEXT);
        titleLbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        titleLbl.setAlignmentX(CENTER_ALIGNMENT);

        subLbl = new JLabel("Librarians and admins sign in to manage the library.", SwingConstants.CENTER);
        subLbl.setFont(Theme.FONT_SMALL);
        subLbl.setForeground(Theme.MUTED);
        subLbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        subLbl.setAlignmentX(CENTER_ALIGNMENT);

        userField = new Theme.IconField(false, "Enter your username");
        JPanel userGroup = Theme.fieldGroup("Username", userField);
        userGroup.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        userGroup.setAlignmentX(CENTER_ALIGNMENT);

        passField = new Theme.IconField(true, "Enter your password");
        JPanel passGroup = Theme.fieldGroup("Password", passField);
        passGroup.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        passGroup.setAlignmentX(CENTER_ALIGNMENT);

        JPanel optRow = new JPanel(new BorderLayout());
        optRow.setOpaque(false);
        optRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        optRow.setAlignmentX(CENTER_ALIGNMENT);

        JCheckBox keepSigned = new JCheckBox("Keep me signed in");
        keepSigned.setOpaque(false);
        keepSigned.setFont(Theme.FONT_SMALL);
        keepSigned.setForeground(new Color(55, 65, 81));

        JLabel forgotLink = makeLink("Forgot password?", e -> showAccountHelp());
        optRow.add(keepSigned, BorderLayout.WEST);
        optRow.add(forgotLink, BorderLayout.EAST);

        errorLbl = new JLabel(" ", SwingConstants.CENTER);
        errorLbl.setFont(Theme.FONT_SMALL);
        errorLbl.setForeground(Theme.RED);
        errorLbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        errorLbl.setAlignmentX(CENTER_ALIGNMENT);

        Theme.RoundButton loginBtn = Theme.primaryBtn("Log in");
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setPreferredSize(new Dimension(340, 44));
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.setAlignmentX(CENTER_ALIGNMENT);
        loginBtn.addActionListener(e -> signIn());
        getRootPane().setDefaultButton(loginBtn);

        JLabel deskNote = new JLabel("Students: please transact at the library desk.", SwingConstants.CENTER);
        deskNote.setFont(Theme.FONT_SMALL);
        deskNote.setForeground(new Color(75, 85, 99));
        deskNote.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        deskNote.setAlignmentX(CENTER_ALIGNMENT);

        form.add(logoLbl);
        form.add(Box.createVerticalStrut(12));
        form.add(titleLbl);
        form.add(Box.createVerticalStrut(3));
        form.add(subLbl);
        form.add(Box.createVerticalStrut(22));
        form.add(userGroup);
        form.add(Box.createVerticalStrut(14));
        form.add(passGroup);
        form.add(Box.createVerticalStrut(10));
        form.add(optRow);
        form.add(Box.createVerticalStrut(6));
        form.add(errorLbl);
        form.add(Box.createVerticalStrut(6));
        form.add(loginBtn);
        form.add(Box.createVerticalStrut(16));
        form.add(deskNote);

        rightSheet.add(form, BorderLayout.CENTER);
        root.add(left, BorderLayout.CENTER);
        root.add(rightSheet, BorderLayout.EAST);
        add(root);
        pack();
        setLocationRelativeTo(null);
    }

    private JLabel makeLink(String text, java.awt.event.ActionListener action) {
        JLabel lbl = new JLabel("<html><u>" + text + "</u></html>");
        lbl.setFont(Theme.FONT_SMALL);
        lbl.setForeground(Theme.GREEN);
        lbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lbl.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                action.actionPerformed(null);
            }
        });
        return lbl;
    }

    private void showAccountHelp() {
        Theme.info(this, "Library Accounts",
                "Available Accounts (Username / Password):\n\n"
                        + "Admin     : alice.garcia / admin123\n"
                        + "Librarian : carlo.reyes / librarian123\n\n"
                        + "Usernames follow firstname.lastname.\n\n"
                        + "Students don't have accounts. The librarian\nrecords their transactions at the desk.");
    }

    private void signIn() {
        String username = userField.getValue().trim();
        String pass = passField.getValue();
        if (username.isEmpty() || pass.isEmpty()) {
            errorLbl.setText("Please enter both username and password.");
            return;
        }
        User user = library.authenticate(username, pass);
        if (user == null) {
            errorLbl.setText("Invalid username or password.");
            return;
        }
        dispose();
        if (user instanceof Admin || user instanceof Librarian) {
            new AdminUI(library, user).setVisible(true);   // Staff portal
        }
    }
}
