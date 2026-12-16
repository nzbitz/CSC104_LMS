package ui;

import data.Library;
import model.ActivityLog;
import model.Admin;
import model.Book;
import model.BorrowRecord;
import model.BorrowingPolicy;
import model.ClearanceHold;
import model.DamageFee;
import model.Librarian;
import model.Student;
import model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

// Staff Portal for the Librarian and the Admin (Figure 1: Librarian + Admin use cases)
// Students do not log in: they go to the library desk and the staff records every transaction here.
// The Admin sees every page; a Librarian does not see "Librarians" and "Reports & rules".
public class AdminUI extends JFrame {
    private final Library library;
    private final User staff;          // Admin or Librarian
    private final boolean isAdmin;

    private final CardLayout cards = new CardLayout();
    private final JPanel mainArea;
    private final LinkedHashMap<String, Theme.DarkNavButton> navButtons = new LinkedHashMap<>();

    // Dashboard components
    private Theme.RingGauge ringTotal, ringAvail, ringBorrowed;
    private JPanel currentBorrowedBox, activityListBox;
    private Theme.SearchField dashSearch;
    private JLabel dashAllLbl, dashAvailLbl, dashBorLbl;
    private String dashFilter = "All";
    private DefaultTableModel dashModel;
    private JTable dashTable;
    private ArrayList<Book> dashShown = new ArrayList<>();

    // Catalog components
    private Theme.SearchField catSearch;
    private Theme.RoundButton catAllBtn, catAvailBtn, catBorBtn;
    private String catFilter = "All";
    private DefaultTableModel catModel;
    private JTable catTable;
    private JLabel catFooterLbl;
    private ArrayList<Book> catShown = new ArrayList<>();

    // Borrowed Books components
    private Theme.SearchField borSearch;
    private DefaultTableModel borModel;
    private JTable borTable;
    private JLabel borFooterLbl;
    private ArrayList<BorrowRecord> borShown = new ArrayList<>();

    // Students components
    private Theme.SearchField stuSearch;
    private DefaultTableModel stuModel;
    private JLabel stuFooterLbl;
    private ArrayList<Student> stuShown = new ArrayList<>();

    // Clearance components
    private DefaultTableModel holdModel, feeModel;
    private ArrayList<ClearanceHold> holdShown = new ArrayList<>();
    private ArrayList<DamageFee> feeShown = new ArrayList<>();

    // Admin-only components
    private DefaultTableModel libModel;
    private ArrayList<Librarian> libShown = new ArrayList<>();
    private JTextArea reportArea;
    private Theme.RoundInput loanDaysField, maxBooksField, hoursPerDayField;

    public AdminUI(Library library, User staff) {
        super("Caraga State University - Library Management System");
        this.library = library;
        this.staff = staff;
        this.isAdmin = staff instanceof Admin;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 700));
        setPreferredSize(new Dimension(1180, 740));
        setLayout(new BorderLayout());

        // Left Dark CSU Forest Sidebar
        JPanel sidebar = new JPanel(new BorderLayout(0, 18));
        sidebar.setPreferredSize(new Dimension(218, 0));
        sidebar.setBackground(Theme.FOREST);
        sidebar.setBorder(new EmptyBorder(22, 16, 18, 16));

        JPanel brand = new JPanel();
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setOpaque(false);
        JLabel uni = new JLabel("CARAGA STATE UNIVERSITY");
        uni.setFont(new Font("Segoe UI", Font.BOLD, 10));
        uni.setForeground(new Color(169, 198, 180));
        uni.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
        uni.setAlignmentX(LEFT_ALIGNMENT);
        JLabel libLbl = new JLabel("Library");
        libLbl.setFont(new Font("Segoe UI", Font.BOLD, 20));
        libLbl.setForeground(Color.WHITE);
        libLbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        libLbl.setAlignmentX(LEFT_ALIGNMENT);
        brand.add(uni);
        brand.add(Box.createVerticalStrut(2));
        brand.add(libLbl);

        JPanel navPanel = new JPanel();
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));
        navPanel.setOpaque(false);
        addNav(navPanel, "DASH", "Dashboard", "dashboard");
        addNav(navPanel, "CAT", "Catalog", "catalog");
        addNav(navPanel, "BOR", "Borrowed books", "borrowed");
        addNav(navPanel, "STU", "Students", "students");
        addNav(navPanel, "CLR", "Clearance", "clearance");
        if (isAdmin) {
            addNav(navPanel, "LIB", "Librarians", "librarians");
            addNav(navPanel, "REP", "Reports & rules", "reports");
        }

        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setOpaque(false);
        JLabel staffName = new JLabel(staff.getName());
        staffName.setFont(Theme.FONT_BOLD);
        staffName.setForeground(Color.WHITE);
        staffName.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        staffName.setAlignmentX(LEFT_ALIGNMENT);
        String subtitle = isAdmin ? ((Admin) staff).getTitle() + " (Admin)" : "Librarian " + ((Librarian) staff).getEmployeeId();
        JLabel staffTitle = new JLabel(subtitle);
        staffTitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        staffTitle.setForeground(new Color(169, 198, 180));
        staffTitle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        staffTitle.setAlignmentX(LEFT_ALIGNMENT);

        Theme.RoundButton logoutBtn = new Theme.RoundButton("Log out", Theme.WHITE, Theme.TEXT, new Color(243, 244, 246));
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        logoutBtn.setAlignmentX(LEFT_ALIGNMENT);
        logoutBtn.addActionListener(e -> {
            staff.logout();
            dispose();
            new LoginUI(library).setVisible(true);
        });

        bottom.add(staffName);
        bottom.add(staffTitle);
        bottom.add(Box.createVerticalStrut(12));
        bottom.add(logoutBtn);

        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(navPanel, BorderLayout.CENTER);
        sidebar.add(bottom, BorderLayout.SOUTH);

        mainArea = new JPanel(cards);
        mainArea.setBackground(Theme.BG);
        mainArea.setBorder(new EmptyBorder(24, 28, 22, 28));
        mainArea.add(buildDashboardPage(), "DASH");
        mainArea.add(buildCatalogPage(), "CAT");
        mainArea.add(buildBorrowedPage(), "BOR");
        mainArea.add(buildStudentsPage(), "STU");
        mainArea.add(buildClearancePage(), "CLR");
        if (isAdmin) {
            mainArea.add(buildLibrariansPage(), "LIB");
            mainArea.add(buildReportsPage(), "REP");
        }

        add(sidebar, BorderLayout.WEST);
        add(mainArea, BorderLayout.CENTER);

        showPage("DASH");
        pack();
        setLocationRelativeTo(null);
    }

    private void addNav(JPanel navPanel, String key, String text, String icon) {
        Theme.DarkNavButton btn = new Theme.DarkNavButton(text, icon);
        btn.addActionListener(e -> showPage(key));
        navPanel.add(btn);
        navPanel.add(Box.createVerticalStrut(4));
        navButtons.put(key, btn);
    }

    public void showPage(String key) {
        refreshAll();
        cards.show(mainArea, key);
        for (String k : navButtons.keySet()) {
            navButtons.get(k).setActive(k.equals(key));
        }
    }

    // --- Dashboard ---
    private JPanel buildDashboardPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);

        // Top Bar
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JPanel titles = Theme.pageTitle("Dashboard",
                LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")));

        JPanel rightTop = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        rightTop.setOpaque(false);
        dashSearch = new Theme.SearchField("Search books by title", 220);
        dashSearch.getField().addActionListener(e -> {
            catSearch.getField().setText(dashSearch.getText());
            showPage("CAT");
        });
        Theme.RoundButton addBtn = Theme.primaryBtn("Add book");
        addBtn.addActionListener(e -> openBookDialog(null));
        rightTop.add(dashSearch);
        rightTop.add(addBtn);

        top.add(titles, BorderLayout.WEST);
        top.add(rightTop, BorderLayout.EAST);

        // Upper Card: 3 Ring Gauges + Currently Borrowed
        Theme.RoundCard upperCard = new Theme.RoundCard(new GridBagLayout(), 16, 20);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH;
        g.gridy = 0;

        JPanel rings = new JPanel(new GridLayout(1, 3, 10, 0));
        rings.setOpaque(false);
        ringTotal = new Theme.RingGauge("Total Library Books", Theme.FOREST);
        ringAvail = new Theme.RingGauge("Available Books", Theme.GREEN);
        ringBorrowed = new Theme.RingGauge("Borrowed Books", Theme.AMBER);
        rings.add(ringTotal); rings.add(ringAvail); rings.add(ringBorrowed);

        JPanel divider = new JPanel();
        divider.setBackground(Theme.BORDER);
        divider.setPreferredSize(new Dimension(1, 110));

        JPanel curPanel = new JPanel(new BorderLayout(0, 6));
        curPanel.setOpaque(false);
        curPanel.setBorder(new EmptyBorder(6, 18, 6, 4));
        JLabel curTitle = new JLabel("Currently borrowed");
        curTitle.setFont(Theme.FONT_SMALL);
        curTitle.setForeground(Theme.MUTED);
        currentBorrowedBox = new JPanel();
        currentBorrowedBox.setLayout(new BoxLayout(currentBorrowedBox, BoxLayout.Y_AXIS));
        currentBorrowedBox.setOpaque(false);
        curPanel.add(curTitle, BorderLayout.NORTH);
        curPanel.add(currentBorrowedBox, BorderLayout.CENTER);

        g.gridx = 0; g.weightx = 0.62; upperCard.add(rings, g);
        g.gridx = 1; g.weightx = 0.0; g.fill = GridBagConstraints.VERTICAL; upperCard.add(divider, g);
        g.gridx = 2; g.weightx = 0.38; g.fill = GridBagConstraints.BOTH; upperCard.add(curPanel, g);

        // Lower Split: Left Catalog Quick View (65%) + Right Recent Activity (35%)
        JPanel lower = new JPanel(new GridBagLayout());
        lower.setOpaque(false);

        Theme.RoundCard catCard = new Theme.RoundCard(new BorderLayout(0, 10), 16, 18);
        JPanel catTop = new JPanel(new BorderLayout());
        catTop.setOpaque(false);
        JLabel cLbl = new JLabel("Catalog");
        cLbl.setFont(Theme.FONT_H2);

        JPanel tabsRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        tabsRow.setOpaque(false);
        dashAllLbl = makeFilterLink("All", () -> { dashFilter = "All"; refreshDashboard(); });
        dashAvailLbl = makeFilterLink("Available", () -> { dashFilter = "Available"; refreshDashboard(); });
        dashBorLbl = makeFilterLink("Borrowed", () -> { dashFilter = "Borrowed"; refreshDashboard(); });
        tabsRow.add(dashAllLbl); tabsRow.add(dashAvailLbl); tabsRow.add(dashBorLbl);
        catTop.add(cLbl, BorderLayout.WEST);
        catTop.add(tabsRow, BorderLayout.EAST);

        dashModel = Theme.readOnlyModel("TITLE", "AUTHOR", "ISBN", "STATUS", "ACTIONS");
        dashTable = new JTable(dashModel);
        Theme.styleTable(dashTable);
        dashTable.getColumnModel().getColumn(0).setPreferredWidth(165);
        dashTable.getColumnModel().getColumn(2).setPreferredWidth(58);
        dashTable.getColumnModel().getColumn(3).setPreferredWidth(92);
        dashTable.getColumnModel().getColumn(4).setPreferredWidth(132);
        dashTable.getColumnModel().getColumn(3).setCellRenderer(new Theme.StatusDotRenderer());
        dashTable.getColumnModel().getColumn(4).setCellRenderer(new Theme.TwoActionRenderer("Edit", "Remove", false));
        attachBookTableClick(dashTable, () -> dashShown);

        catCard.add(catTop, BorderLayout.NORTH);
        catCard.add(Theme.wrapTable(dashTable), BorderLayout.CENTER);

        Theme.RoundCard actCard = new Theme.RoundCard(new BorderLayout(0, 12), 16, 18);
        JLabel actLbl = new JLabel("Recent activity");
        actLbl.setFont(Theme.FONT_H2);
        activityListBox = new JPanel();
        activityListBox.setLayout(new BoxLayout(activityListBox, BoxLayout.Y_AXIS));
        activityListBox.setOpaque(false);
        actCard.add(actLbl, BorderLayout.NORTH);
        actCard.add(activityListBox, BorderLayout.CENTER);

        GridBagConstraints lg = new GridBagConstraints();
        lg.gridy = 0; lg.fill = GridBagConstraints.BOTH; lg.weighty = 1.0;
        lg.gridx = 0; lg.weightx = 0.65; lg.insets = new Insets(0, 0, 0, 16);
        lower.add(catCard, lg);
        lg.gridx = 1; lg.weightx = 0.35; lg.insets = new Insets(0, 0, 0, 0);
        lower.add(actCard, lg);

        JPanel center = new JPanel(new BorderLayout(0, 16));
        center.setOpaque(false);
        center.add(upperCard, BorderLayout.NORTH);
        center.add(lower, BorderLayout.CENTER);

        page.add(top, BorderLayout.NORTH);
        page.add(center, BorderLayout.CENTER);
        return page;
    }

    private JLabel makeFilterLink(String text, Runnable onClick) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(Theme.FONT_SMALL);
        lbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lbl.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { onClick.run(); }
        });
        return lbl;
    }

    // --- Catalog (Add / edit book, Remove / archive book) ---
    private JPanel buildCatalogPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);

        Theme.RoundButton addBtn = Theme.primaryBtn("Add book");
        addBtn.addActionListener(e -> openBookDialog(null));

        Theme.RoundCard card = new Theme.RoundCard(new BorderLayout(0, 14), 16, 18);

        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        catSearch = new Theme.SearchField("Search by title", 280);
        onTyping(catSearch, this::refreshCatalog);

        catAllBtn = Theme.pillBtn("All", true);
        catAvailBtn = Theme.pillBtn("Available", false);
        catBorBtn = Theme.pillBtn("Borrowed", false);
        catAllBtn.addActionListener(e -> { catFilter = "All"; refreshCatalog(); });
        catAvailBtn.addActionListener(e -> { catFilter = "Available"; refreshCatalog(); });
        catBorBtn.addActionListener(e -> { catFilter = "Borrowed"; refreshCatalog(); });

        JPanel pills = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pills.setOpaque(false);
        pills.add(catAllBtn); pills.add(catAvailBtn); pills.add(catBorBtn);
        bar.add(catSearch, BorderLayout.WEST);
        bar.add(pills, BorderLayout.EAST);

        catModel = Theme.readOnlyModel("TITLE", "AUTHOR", "ISBN", "STATUS", "ACTIONS");
        catTable = new JTable(catModel);
        Theme.styleTable(catTable);
        catTable.getColumnModel().getColumn(0).setPreferredWidth(220);
        catTable.getColumnModel().getColumn(1).setPreferredWidth(185);
        catTable.getColumnModel().getColumn(2).setPreferredWidth(70);
        catTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        catTable.getColumnModel().getColumn(4).setPreferredWidth(145);
        catTable.getColumnModel().getColumn(3).setCellRenderer(new Theme.StatusPillRenderer());
        catTable.getColumnModel().getColumn(4).setCellRenderer(new Theme.TwoActionRenderer("Edit", "Remove", true));
        attachBookTableClick(catTable, () -> catShown);

        catFooterLbl = new JLabel();
        JLabel noteLbl = new JLabel("A borrowed book can't be removed until it is returned.");
        noteLbl.setFont(Theme.FONT_SMALL);
        noteLbl.setForeground(Theme.MUTED);

        card.add(bar, BorderLayout.NORTH);
        card.add(Theme.wrapTable(catTable), BorderLayout.CENTER);
        card.add(footer(catFooterLbl, noteLbl), BorderLayout.SOUTH);

        page.add(header("Catalog", "Add, update and remove books.", addBtn), BorderLayout.NORTH);
        page.add(card, BorderLayout.CENTER);
        return page;
    }

    // --- Borrowed Books (Issue book, Process return, Track overdue) ---
    private JPanel buildBorrowedPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);

        borSearch = new Theme.SearchField("Search student or book", 240);
        onTyping(borSearch, this::refreshBorrowed);
        Theme.RoundButton issueBtn = Theme.primaryBtn("Issue book");
        issueBtn.addActionListener(e -> openIssueDialog());

        Theme.RoundCard card = new Theme.RoundCard(new BorderLayout(0, 10), 14, 18);
        borModel = Theme.readOnlyModel("STUDENT NAME", "STUDENT ID", "BORROWED BOOK TITLE", "BORROWED", "DUE DATE", "STATUS", "ACTION");
        borTable = new JTable(borModel);
        Theme.styleTable(borTable);
        borTable.getColumnModel().getColumn(2).setPreferredWidth(220);
        borTable.getColumnModel().getColumn(5).setCellRenderer(new Theme.StatusPillRenderer());
        borTable.getColumnModel().getColumn(6).setCellRenderer(new Theme.SingleActionRenderer("Return"));
        onActionClick(borTable, 6, (row, left) -> openReturnDialog(borShown.get(row)));

        borFooterLbl = new JLabel();
        JLabel noteLbl = new JLabel("Overdue loans block the student's clearance.");
        noteLbl.setFont(Theme.FONT_SMALL);
        noteLbl.setForeground(Theme.MUTED);

        card.add(Theme.wrapTable(borTable), BorderLayout.CENTER);
        card.add(footer(borFooterLbl, noteLbl), BorderLayout.SOUTH);


        page.add(header("Borrowed books", "Loans recorded at the library desk.", borSearch, issueBtn), BorderLayout.NORTH);
        page.add(card, BorderLayout.CENTER);
        return page;
    }

    // --- Students (Register, Search, Update student record) ---
    private JPanel buildStudentsPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);

        Theme.RoundButton regBtn = Theme.primaryBtn("Register student");
        regBtn.addActionListener(e -> openStudentDialog(null));

        Theme.RoundCard card = new Theme.RoundCard(new BorderLayout(0, 14), 16, 18);
        stuSearch = new Theme.SearchField("Search name, student ID or course", 280);
        onTyping(stuSearch, this::refreshStudents);
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        bar.add(stuSearch, BorderLayout.WEST);

        stuModel = Theme.readOnlyModel("NAME", "STUDENT ID", "COURSE", "YEAR", "BORROWED", "CLEARANCE", "ACTIONS");
        JTable stuTable = new JTable(stuModel);
        Theme.styleTable(stuTable);
        stuTable.getColumnModel().getColumn(0).setPreferredWidth(200);
        stuTable.getColumnModel().getColumn(5).setCellRenderer(new Theme.StatusPillRenderer());
        stuTable.getColumnModel().getColumn(6).setPreferredWidth(140);
        stuTable.getColumnModel().getColumn(6).setCellRenderer(new Theme.TwoActionRenderer("View", "Edit", true));
        onActionClick(stuTable, 6, (row, left) -> {
            if (left) showStudentRecord(stuShown.get(row));
            else openStudentDialog(stuShown.get(row));
        });

        stuFooterLbl = new JLabel();
        card.add(bar, BorderLayout.NORTH);
        card.add(Theme.wrapTable(stuTable), BorderLayout.CENTER);
        card.add(footer(stuFooterLbl, new JLabel()), BorderLayout.SOUTH);

        page.add(header("Students", "Register, search and update student records.", regBtn), BorderLayout.NORTH);
        page.add(card, BorderLayout.CENTER);
        return page;
    }

    // --- Clearance (Block / Unblock clearance, Assign + Log service hours, Damage fees) ---
    private JPanel buildClearancePage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);

        Theme.RoundButton trackBtn = Theme.primaryBtn("Track overdue");
        trackBtn.addActionListener(e -> {
            int made = library.trackOverdue();
            Theme.info(this, "Track overdue", made == 0
                    ? "No new overdue books found."
                    : made + " student(s) blocked and notified about overdue books.");
            refreshAll();
        });

        // Holds table
        Theme.RoundCard holdCard = new Theme.RoundCard(new BorderLayout(0, 10), 14, 18);
        holdModel = Theme.readOnlyModel("STUDENT", "STUDENT ID", "OVERDUE BOOK", "REQUIRED HRS", "RENDERED HRS", "STATUS", "ACTIONS");
        JTable holdTable = new JTable(holdModel);
        Theme.styleTable(holdTable);
        holdTable.getColumnModel().getColumn(2).setPreferredWidth(190);
        holdTable.getColumnModel().getColumn(6).setPreferredWidth(145);
        holdTable.getColumnModel().getColumn(5).setCellRenderer(new Theme.StatusPillRenderer());
        holdTable.getColumnModel().getColumn(6).setCellRenderer(new Theme.TwoActionRenderer("Hours", "Unblock", true));
        onActionClick(holdTable, 6, (row, left) -> {
            ClearanceHold hold = holdShown.get(row);
            if (left) {
                openHoursDialog(hold);
            } else {
                try {
                    library.unblockClearance(staff, hold);
                    Theme.saved(this, hold.getStudent().getName() + "'s clearance is unblocked.");
                    refreshAll();
                } catch (RuntimeException ex) {
                    Theme.error(this, ex.getMessage());
                }
            }
        });
        holdCard.add(Theme.cardTitle("Clearance holds"), BorderLayout.NORTH);
        holdCard.add(Theme.wrapTable(holdTable), BorderLayout.CENTER);

        // Damage fees table
        Theme.RoundCard feeCard = new Theme.RoundCard(new BorderLayout(0, 10), 14, 18);
        feeModel = Theme.readOnlyModel("STUDENT", "BOOK", "DAMAGE NOTES", "AMOUNT", "STATUS", "ACTION");
        JTable feeTable = new JTable(feeModel);
        Theme.styleTable(feeTable);
        feeTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        feeTable.getColumnModel().getColumn(4).setCellRenderer(new Theme.StatusPillRenderer());
        feeTable.getColumnModel().getColumn(5).setCellRenderer(new Theme.SingleActionRenderer("Collect"));
        onActionClick(feeTable, 5, (row, left) -> {
            DamageFee fee = feeShown.get(row);
            try {
                library.markFeePaid(staff, fee);
                Theme.saved(this, Library.peso(fee.getAmount()) + " collected from " + fee.getRecord().getStudent().getName() + ".");
                refreshAll();
            } catch (RuntimeException ex) {
                Theme.error(this, ex.getMessage());
            }
        });
        feeCard.add(Theme.cardTitle("Damage fees"), BorderLayout.NORTH);
        feeCard.add(Theme.wrapTable(feeTable), BorderLayout.CENTER);

        JPanel center = new JPanel(new GridLayout(2, 1, 0, 16));
        center.setOpaque(false);
        center.add(holdCard);
        center.add(feeCard);

        page.add(header("Clearance", "Overdue holds, service hours and damage fees.", trackBtn), BorderLayout.NORTH);
        page.add(center, BorderLayout.CENTER);
        return page;
    }

    // --- Admin: Manage librarian accounts ---
    private JPanel buildLibrariansPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);

        Theme.RoundButton addBtn = Theme.primaryBtn("Add librarian");
        addBtn.addActionListener(e -> openLibrarianDialog());

        Theme.RoundCard card = new Theme.RoundCard(new BorderLayout(0, 10), 14, 18);
        libModel = Theme.readOnlyModel("NAME", "EMPLOYEE ID", "USERNAME", "ACTION");
        JTable libTable = new JTable(libModel);
        Theme.styleTable(libTable);
        libTable.getColumnModel().getColumn(3).setCellRenderer(new Theme.SingleActionRenderer("Remove"));
        onActionClick(libTable, 3, (row, left) -> {
            Librarian l = libShown.get(row);
            int ok = JOptionPane.showConfirmDialog(this, "Remove librarian " + l.getName() + "?",
                    "Remove librarian", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                ((Admin) staff).removeLibrarian(library, l);
                Theme.saved(this, "Librarian " + l.getName() + " removed.");
                refreshAll();
            }
        });
        card.add(Theme.wrapTable(libTable), BorderLayout.CENTER);

        page.add(header("Librarians", "Manage librarian accounts.", addBtn), BorderLayout.NORTH);
        page.add(card, BorderLayout.CENTER);
        return page;
    }

    // --- Admin: Generate reports, Set borrowing rules, Back up data ---
    private JPanel buildReportsPage() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setOpaque(false);
        Admin admin = (Admin) staff;

        // Left: report
        Theme.RoundCard reportCard = new Theme.RoundCard(new BorderLayout(0, 12), 16, 18);
        reportArea = new JTextArea();
        reportArea.setEditable(false);
        reportArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        reportArea.setForeground(Theme.TEXT);
        reportArea.setBorder(new EmptyBorder(4, 2, 4, 2));

        Theme.RoundButton genBtn = Theme.primaryBtn("Generate report");
        genBtn.addActionListener(e -> reportArea.setText(admin.generateReport(library)));
        Theme.RoundButton backupBtn = Theme.pillBtn("Back up data", false);
        backupBtn.addActionListener(e -> {
            try {
                String path = admin.backupData(library);
                Theme.saved(this, "Backup saved to:\n" + path);
                refreshAll();
            } catch (RuntimeException ex) {
                Theme.error(this, ex.getMessage());
            }
        });
        JPanel reportBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        reportBtns.setOpaque(false);
        reportBtns.add(genBtn);
        reportBtns.add(backupBtn);

        reportCard.add(Theme.cardTitle("Library report"), BorderLayout.NORTH);
        JScrollPane reportScroll = new JScrollPane(reportArea);
        reportScroll.setBorder(BorderFactory.createEmptyBorder());
        reportCard.add(reportScroll, BorderLayout.CENTER);
        reportCard.add(reportBtns, BorderLayout.SOUTH);

        // Right: borrowing rules
        Theme.RoundCard rulesCard = new Theme.RoundCard(new BorderLayout(0, 12), 16, 18);
        rulesCard.setPreferredSize(new Dimension(300, 0));
        loanDaysField = new Theme.RoundInput(10);
        maxBooksField = new Theme.RoundInput(10);
        hoursPerDayField = new Theme.RoundInput(10);
        JPanel rulesForm = new JPanel();
        rulesForm.setLayout(new BoxLayout(rulesForm, BoxLayout.Y_AXIS));
        rulesForm.setOpaque(false);
        for (JComponent c : new JComponent[]{
                Theme.fieldGroup("Loan days", loanDaysField),
                Theme.fieldGroup("Max books per student", maxBooksField),
                Theme.fieldGroup("Service hours per overdue day", hoursPerDayField)}) {
            c.setAlignmentX(LEFT_ALIGNMENT);
            c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
            rulesForm.add(c);
            rulesForm.add(Box.createVerticalStrut(12));
        }
        Theme.RoundButton saveRules = Theme.primaryBtn("Save rules");
        saveRules.addActionListener(e -> {
            try {
                admin.setBorrowingRules(library, toInt(loanDaysField.getText()),
                        toInt(maxBooksField.getText()), toInt(hoursPerDayField.getText()));
                Theme.saved(this, "Borrowing rules: " + library.getPolicy());
                refreshAll();
            } catch (RuntimeException ex) {
                Theme.error(this, ex.getMessage());
            }
        });
        JPanel saveWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        saveWrap.setOpaque(false);
        saveWrap.add(saveRules);

        rulesCard.add(Theme.cardTitle("Borrowing rules"), BorderLayout.NORTH);
        rulesCard.add(rulesForm, BorderLayout.CENTER);
        rulesCard.add(saveWrap, BorderLayout.SOUTH);

        JPanel center = new JPanel(new BorderLayout(16, 0));
        center.setOpaque(false);
        center.add(reportCard, BorderLayout.CENTER);
        center.add(rulesCard, BorderLayout.EAST);

        page.add(header("Reports & rules", "Generate reports, set borrowing rules and back up data."), BorderLayout.NORTH);
        page.add(center, BorderLayout.CENTER);
        return page;
    }

    // ===================== Dialogs =====================

    private void openBookDialog(Book existing) {
        boolean isNew = (existing == null);
        Theme.RoundInput isbnField = new Theme.RoundInput(22);
        Theme.RoundInput titleField = new Theme.RoundInput(22);
        Theme.RoundInput authorField = new Theme.RoundInput(22);
        if (!isNew) {
            isbnField.setText(existing.getIsbn());
            isbnField.setEditable(false);
            titleField.setText(existing.getTitle());
            authorField.setText(existing.getAuthor());
        }
        formDialog(isNew ? "Add Book" : "Edit Book", "Save", new JComponent[]{
                Theme.fieldGroup("ISBN", isbnField),
                Theme.fieldGroup("Book Title", titleField),
                Theme.fieldGroup("Author", authorField)}, () -> {
            if (isNew) {
                library.addBook(staff, isbnField.getText(), titleField.getText(), authorField.getText());
                return "Book '" + titleField.getText().trim() + "' added to catalog.";
            }
            library.updateBookByIsbn(staff, existing.getIsbn(), titleField.getText(), authorField.getText());
            return "Book '" + existing.getTitle() + "' updated.";
        });
    }

    // Figure 3: Enter student, book and borrow date -> Verify record and holds -> Record loan, set due date
    private void openIssueDialog() {
        JComboBox<Student> studentBox = new JComboBox<>(library.getStudents().toArray(new Student[0]));
        JComboBox<Book> bookBox = new JComboBox<>(library.searchByTitle("", "Available").toArray(new Book[0]));
        Theme.RoundInput dateField = new Theme.RoundInput(22);
        dateField.setText(LocalDate.now().toString());   // today, e.g. 2026-12-16
        formDialog("Issue Book", "Issue", new JComponent[]{
                Theme.fieldGroup("Student", studentBox),
                Theme.fieldGroup("Available book", bookBox),
                Theme.fieldGroup("Borrow date (YYYY-MM-DD)", dateField)}, () -> {
            BorrowRecord rec = library.borrowBook(staff, (Student) studentBox.getSelectedItem(),
                    (Book) bookBox.getSelectedItem(), toDate(dateField.getText()));
            return "'" + rec.getBook().getTitle() + "' issued to " + rec.getStudent().getName()
                    + ".\nBorrowed: " + rec.getBorrowDateText()
                    + "\nDue date: " + rec.getDueDateText() + " (tell the student)";
        });
    }

    // View student loans & clearance (what the student would ask at the desk)
    private void showStudentRecord(Student s) {
        StringBuilder sb = new StringBuilder();
        sb.append(s.displayInfo()).append("\n\nBORROWED BOOKS\n");
        ArrayList<BorrowRecord> loans = library.getLoansOfStudent(s);
        if (loans.isEmpty()) sb.append("  none\n");
        for (BorrowRecord r : loans) {
            sb.append("  - ").append(r.getBook().getTitle()).append(", due ").append(r.getDueDateText())
                    .append(" (").append(r.getLoanStatus()).append(")\n");
        }
        sb.append("\nCLEARANCE: ").append(library.getClearanceStatus(s)).append("\n");
        ClearanceHold hold = library.getActiveHold(s);
        if (hold != null) {
            sb.append("  Service hours: ").append(hold.getHoursRendered()).append(" of ")
                    .append(hold.getRequiredHours()).append(" rendered\n");
        }
        double unpaid = library.getUnpaidFeeTotal(s);
        if (unpaid > 0) {
            sb.append("  Unpaid damage fee: ").append(Library.peso(unpaid)).append("\n");
        }
        Theme.info(this, "Student Record", sb.toString());
    }

    // Figure 3: Accept returned book -> Inspect book condition -> Damaged? -> Collect damage fee -> On hold?
    private void openReturnDialog(BorrowRecord rec) {
        JComboBox<String> conditionBox = new JComboBox<>(new String[]{"Good", "Damaged"});
        Theme.RoundInput notesField = new Theme.RoundInput(22);
        Theme.RoundInput feeField = new Theme.RoundInput(22);
        JLabel info = new JLabel(rec.getBook().getTitle() + " - " + rec.getStudent().getName()
                + (rec.isOverdue() ? " (" + rec.getDaysOverdue() + " day/s overdue)" : ""));
        info.setFont(Theme.FONT_SMALL);
        info.setForeground(Theme.MUTED);

        formDialog("Process Return", "Accept return", new JComponent[]{
                info,
                Theme.fieldGroup("Book condition", conditionBox),
                Theme.fieldGroup("Damage notes (if damaged)", notesField),
                Theme.fieldGroup("Damage fee in PHP (if damaged)", feeField)}, () -> {
            String condition = (String) conditionBox.getSelectedItem();
            double fee = "Damaged".equals(condition) ? toMoney(feeField.getText()) : 0;
            DamageFee df = library.processReturn(rec.getBook(), staff, condition, notesField.getText(), fee);

            String msg = "'" + rec.getBook().getTitle() + "' returned and is now Available.";
            if (df != null) {
                msg += "\nDamage fee of " + Library.peso(df.getAmount()) + " recorded (unpaid).";
            }
            ClearanceHold hold = library.getActiveHold(rec.getStudent());
            if (hold != null) {
                msg += "\n" + rec.getStudent().getName() + " is still on hold: "
                        + hold.getRemainingHours() + " service hour(s) left.";
            }
            return msg;
        });
    }

    // Register student (existing == null) or Update student record
    private void openStudentDialog(Student existing) {
        boolean isNew = (existing == null);
        Theme.RoundInput nameField = new Theme.RoundInput(22);
        Theme.RoundInput idField = new Theme.RoundInput(22);
        Theme.RoundInput courseField = new Theme.RoundInput(22);
        Theme.RoundInput yearField = new Theme.RoundInput(22);

        if (isNew) {
            formDialog("Register Student", "Register", new JComponent[]{
                    Theme.fieldGroup("Full name", nameField),
                    Theme.fieldGroup("Student ID (e.g. 251-00001)", idField),
                    Theme.fieldGroup("Course", courseField),
                    Theme.fieldGroup("Year level", yearField)}, () -> {
                Student m = library.registerStudent(staff, nameField.getText(), idField.getText(),
                        courseField.getText(), yearField.getText());
                return "Student " + m.getName() + " (" + m.getStudentId() + ") registered.";
            });
        } else {
            nameField.setText(existing.getName());
            idField.setText(existing.getStudentId());
            idField.setEditable(false);
            courseField.setText(existing.getCourse());
            yearField.setText(existing.getYearLevel());
            formDialog("Update Student Record", "Save", new JComponent[]{
                    Theme.fieldGroup("Student ID", idField),
                    Theme.fieldGroup("Full name", nameField),
                    Theme.fieldGroup("Course", courseField),
                    Theme.fieldGroup("Year level", yearField)}, () -> {
                library.updateStudent(staff, existing, nameField.getText(), courseField.getText(), yearField.getText());
                return "Record of " + existing.getName() + " updated.";
            });
        }
    }

    // Assign service hours + Log service hours (Figure 3: Verify and log hours -> Hours met?)
    private void openHoursDialog(ClearanceHold hold) {
        if (!hold.isBlocked()) {
            Theme.error(this, hold.getStudent().getName() + "'s clearance is already cleared.");
            return;
        }
        Theme.RoundInput requiredField = new Theme.RoundInput(22);
        requiredField.setText(String.valueOf(hold.getRequiredHours()));
        Theme.RoundInput todayField = new Theme.RoundInput(22);
        JLabel info = new JLabel(hold.getStudent().getName() + " has rendered " + hold.getHoursRendered()
                + " of " + hold.getRequiredHours() + " hours.");
        info.setFont(Theme.FONT_SMALL);
        info.setForeground(Theme.MUTED);

        formDialog("Service Hours", "Save", new JComponent[]{
                info,
                Theme.fieldGroup("Required hours (assign)", requiredField),
                Theme.fieldGroup("Hours rendered today (log)", todayField)}, () -> {
            int required = toInt(requiredField.getText());
            if (required != hold.getRequiredHours()) {
                library.assignServiceHours(staff, hold, required);
            }
            if (!todayField.getText().trim().isEmpty()) {
                library.logServiceHours(staff, hold, toInt(todayField.getText()));
            }
            return hold.getStudent().getName() + ": " + hold.getHoursRendered() + " of " + hold.getRequiredHours()
                    + " hours rendered." + (hold.canUnblock() ? "\nHours met. Clearance can now be unblocked." : "");
        });
    }

    private void openLibrarianDialog() {
        Theme.RoundInput nameField = new Theme.RoundInput(22);
        Theme.RoundInput passField = new Theme.RoundInput(22);
        JLabel note = new JLabel("Username is made from the name: firstname.lastname");
        note.setFont(Theme.FONT_SMALL);
        note.setForeground(Theme.MUTED);
        formDialog("Add Librarian", "Add", new JComponent[]{
                Theme.fieldGroup("Full name (first and last)", nameField),
                Theme.fieldGroup("Password", passField),
                note}, () -> {
            Librarian l = ((Admin) staff).addLibrarian(library, nameField.getText(), passField.getText());
            return "Librarian " + l.getName() + " (" + l.getEmployeeId() + ") added.\nUsername: " + l.getUsername();
        });
    }

    // Shared small form window: fields on top, Cancel + Save below.
    // onSave returns the success message; if it throws, the error is shown and the dialog stays open.
    private void formDialog(String title, String saveText, JComponent[] fields, Supplier<String> onSave) {
        JDialog d = new JDialog(this, title, Dialog.ModalityType.APPLICATION_MODAL);
        d.setLayout(new BorderLayout());
        d.getContentPane().setBackground(Theme.WHITE);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Theme.WHITE);
        form.setBorder(new EmptyBorder(20, 24, 14, 24));
        for (JComponent c : fields) {
            c.setAlignmentX(LEFT_ALIGNMENT);
            form.add(c);
            form.add(Box.createVerticalStrut(12));
        }

        Theme.RoundButton saveBtn = Theme.primaryBtn(saveText);
        Theme.RoundButton cancelBtn = Theme.pillBtn("Cancel", false);
        cancelBtn.addActionListener(e -> d.dispose());
        saveBtn.addActionListener(e -> {
            try {
                String msg = onSave.get();
                d.dispose();
                Theme.saved(this, msg);
                refreshAll();
            } catch (RuntimeException ex) {
                Theme.error(d, ex.getMessage());
            }
        });

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        bar.setBackground(Theme.BG);
        bar.add(cancelBtn); bar.add(saveBtn);
        d.add(form, BorderLayout.CENTER);
        d.add(bar, BorderLayout.SOUTH);
        d.pack();
        d.setMinimumSize(new Dimension(400, d.getHeight()));
        d.setLocationRelativeTo(this);
        d.setVisible(true);
    }

    // ===================== Small helpers =====================

    // Page header: title + subtitle on the left, any buttons/search fields on the right
    private JPanel header(String title, String subtitle, JComponent... rightItems) {
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        right.setOpaque(false);
        for (JComponent c : rightItems) right.add(c);
        top.add(Theme.pageTitle(title, subtitle), BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);
        return top;
    }

    // Gray footer line under a table: count on the left, note on the right
    private JPanel footer(JLabel left, JLabel right) {
        left.setFont(Theme.FONT_SMALL);
        left.setForeground(Theme.MUTED);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                new EmptyBorder(10, 2, 0, 2)));
        footer.add(left, BorderLayout.WEST);
        footer.add(right, BorderLayout.EAST);
        return footer;
    }

    // Re-runs refresh every time the user types in a search field
    private void onTyping(Theme.SearchField search, Runnable refresh) {
        search.getField().getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refresh.run(); }
            @Override public void removeUpdate(DocumentEvent e) { refresh.run(); }
            @Override public void changedUpdate(DocumentEvent e) { refresh.run(); }
        });
    }

    // Calls onClick(row, clickedLeftHalf) when a cell of the action column is clicked
    private void onActionClick(JTable table, int actionCol, BiConsumer<Integer, Boolean> onClick) {
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                if (row < 0 || row >= table.getRowCount() || col != actionCol) return;
                Rectangle cell = table.getCellRect(row, col, false);
                onClick.accept(row, (e.getX() - cell.x) < (cell.width / 2));
            }
        });
    }

    private void attachBookTableClick(JTable table, Supplier<ArrayList<Book>> listSupplier) {
        onActionClick(table, 4, (row, clickedLeft) -> {
            ArrayList<Book> list = listSupplier.get();
            if (row >= list.size()) return;
            Book book = list.get(row);
            if (clickedLeft) {
                openBookDialog(book);
            } else {
                try {
                    library.removeBookByIsbn(staff, book.getIsbn());
                    Theme.saved(AdminUI.this, "Book '" + book.getTitle() + "' removed.");
                    refreshAll();
                } catch (RuntimeException ex) {
                    Theme.error(AdminUI.this, ex.getMessage());
                }
            }
        });
    }

    private static int toInt(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Please enter a whole number.");
        }
    }

    private static LocalDate toDate(String text) {
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Please enter the borrow date like 2026-12-16 (YYYY-MM-DD).");
        }
    }

    private static double toMoney(String text) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Please enter a valid damage fee amount.");
        }
    }

    // ===================== Refresh =====================

    public void refreshAll() {
        library.trackOverdue();   // Figure 3: Overdue? -> Block clearance
        refreshDashboard();
        refreshCatalog();
        refreshBorrowed();
        refreshStudents();
        refreshClearance();
        if (isAdmin) {
            refreshLibrarians();
            refreshReports();
        }
    }

    private void refreshDashboard() {
        int total = library.getTotalBookCount();
        int avail = library.getAvailableBookCount();
        int borrowed = library.getBorrowedBookCount();

        ringTotal.setValues(total, total, "books");
        ringAvail.setValues(avail, total, "of " + total);
        ringBorrowed.setValues(borrowed, total, "of " + total);

        currentBorrowedBox.removeAll();
        ArrayList<BorrowRecord> recs = library.getBorrowRecords();
        if (recs.isEmpty()) {
            JLabel none = new JLabel("No books currently borrowed.");
            none.setForeground(Theme.MUTED);
            currentBorrowedBox.add(none);
        } else {
            int limit = Math.min(2, recs.size());
            for (int i = 0; i < limit; i++) {
                BorrowRecord r = recs.get(i);
                JLabel bTitle = new JLabel(r.getBook().getTitle());
                bTitle.setFont(Theme.FONT_H2);
                bTitle.setForeground(Theme.TEXT);
                JLabel meta = new JLabel(r.getBook().getAuthor() + ". Borrowed by " + r.getStudent().getName() + " (" + r.getStudent().getStudentId() + ")");
                meta.setFont(Theme.FONT_SMALL);
                meta.setForeground(Theme.MUTED);
                currentBorrowedBox.add(bTitle);
                currentBorrowedBox.add(meta);
                currentBorrowedBox.add(Box.createVerticalStrut(6));
            }
        }
        currentBorrowedBox.revalidate();
        currentBorrowedBox.repaint();

        dashAllLbl.setText("All (" + total + ")");
        dashAvailLbl.setText("Available (" + avail + ")");
        dashBorLbl.setText("Borrowed (" + borrowed + ")");
        dashAllLbl.setForeground("All".equals(dashFilter) ? Theme.GREEN : Theme.MUTED);
        dashAvailLbl.setForeground("Available".equals(dashFilter) ? Theme.GREEN : Theme.MUTED);
        dashBorLbl.setForeground("Borrowed".equals(dashFilter) ? Theme.GREEN : Theme.MUTED);

        dashShown = library.searchByTitle("", dashFilter);
        dashModel.setRowCount(0);
        int showCount = Math.min(6, dashShown.size());
        for (int i = 0; i < showCount; i++) {
            Book b = dashShown.get(i);
            dashModel.addRow(new Object[]{b.getTitle(), b.getAuthor(), b.getIsbn(), b.getStatus(), b.isAvailable()});
        }

        activityListBox.removeAll();
        ArrayList<ActivityLog> logs = library.getActivities();
        int maxLog = Math.min(5, logs.size());
        for (int i = 0; i < maxLog; i++) {
            ActivityLog a = logs.get(i);
            JLabel msg = new JLabel(a.getMessage());
            msg.setFont(Theme.FONT_BOLD);
            msg.setForeground(Theme.TEXT);
            msg.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
            msg.setAlignmentX(LEFT_ALIGNMENT);
            JLabel act = new JLabel(a.getActorInfo());
            act.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            act.setForeground(Theme.MUTED);
            act.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));
            act.setAlignmentX(LEFT_ALIGNMENT);
            activityListBox.add(msg);
            activityListBox.add(act);
            activityListBox.add(Box.createVerticalStrut(10));
        }
        activityListBox.revalidate();
        activityListBox.repaint();
    }

    private void refreshCatalog() {
        int total = library.getTotalBookCount();
        int avail = library.getAvailableBookCount();
        int borrowed = library.getBorrowedBookCount();

        catAllBtn.setText("All (" + total + ")");
        catAvailBtn.setText("Available (" + avail + ")");
        catBorBtn.setText("Borrowed (" + borrowed + ")");
        catAllBtn.setPillStyle("All".equals(catFilter));
        catAvailBtn.setPillStyle("Available".equals(catFilter));
        catBorBtn.setPillStyle("Borrowed".equals(catFilter));

        catShown = library.searchByTitle(catSearch.getText(), catFilter);
        catModel.setRowCount(0);
        for (Book b : catShown) {
            catModel.addRow(new Object[]{b.getTitle(), b.getAuthor(), b.getIsbn(), b.getStatus(), b.isAvailable()});
        }
        catFooterLbl.setText("Showing " + catShown.size() + " of " + total + " books");
    }

    private void refreshBorrowed() {
        borShown = library.searchBorrowed(borSearch.getText());
        borModel.setRowCount(0);
        for (BorrowRecord r : borShown) {
            borModel.addRow(new Object[]{
                    r.getStudent().getName(), r.getStudent().getStudentId(), r.getBook().getTitle(),
                    r.getBorrowDateText(), r.getDueDateText(), r.getLoanStatus(), "Return"
            });
        }
        borFooterLbl.setText("Showing " + borShown.size() + " of " + library.getBorrowRecords().size()
                + " borrowed books  |  " + library.getOverdueRecords().size() + " overdue");
    }

    private void refreshStudents() {
        stuShown = library.searchStudents(stuSearch.getText());
        stuModel.setRowCount(0);
        for (Student m : stuShown) {
            stuModel.addRow(new Object[]{
                    m.getName(), m.getStudentId(), m.getCourse(), m.getYearLevel(),
                    library.getLoansOfStudent(m).size(), library.getClearanceStatus(m), true
            });
        }
        stuFooterLbl.setText("Showing " + stuShown.size() + " of " + library.getStudents().size() + " students");
    }

    private void refreshClearance() {
        holdShown = library.getHolds();
        holdModel.setRowCount(0);
        for (ClearanceHold h : holdShown) {
            holdModel.addRow(new Object[]{
                    h.getStudent().getName(), h.getStudent().getStudentId(), h.getRecord().getBook().getTitle(),
                    h.getRequiredHours(), h.getHoursRendered(), h.getStatus(), h.isBlocked()
            });
        }
        feeShown = library.getFees();
        feeModel.setRowCount(0);
        for (DamageFee f : feeShown) {
            feeModel.addRow(new Object[]{
                    f.getRecord().getStudent().getName(), f.getRecord().getBook().getTitle(),
                    f.getDamageNotes(), Library.peso(f.getAmount()), f.getStatus(), "Collect"
            });
        }
    }

    private void refreshLibrarians() {
        libShown = library.getLibrarians();
        libModel.setRowCount(0);
        for (Librarian l : libShown) {
            libModel.addRow(new Object[]{l.getName(), l.getEmployeeId(), l.getUsername(), "Remove"});
        }
    }

    private void refreshReports() {
        reportArea.setText(library.generateReport());
        BorrowingPolicy p = library.getPolicy();
        loanDaysField.setText(String.valueOf(p.getLoanDays()));
        maxBooksField.setText(String.valueOf(p.getMaxBooks()));
        hoursPerDayField.setText(String.valueOf(p.getServiceHoursPerDay()));
    }
}
