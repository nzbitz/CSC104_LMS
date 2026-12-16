package ui;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;

// CSU Library Management System Theme & Custom Components (Figures 1-4)
public final class Theme {
    public static final Color BG = new Color(247, 248, 249);          // #F7F8F9
    public static final Color WHITE = Color.WHITE;
    public static final Color BORDER = new Color(229, 231, 235);      // #E5E7EB
    public static final Color TEXT = new Color(17, 24, 39);           // #111827
    public static final Color MUTED = new Color(107, 114, 128);       // #6B7280

    public static final Color FOREST = new Color(18, 62, 36);         // #123E24
    public static final Color FOREST_ACTIVE = new Color(36, 94, 59);  // #245E3B
    public static final Color GREEN = new Color(30, 107, 60);         // #1E6B3C
    public static final Color GREEN_HOVER = new Color(22, 83, 46);    // #16532E
    public static final Color MINT = new Color(231, 244, 236);        // #E7F4EC
    public static final Color GOLD = new Color(223, 184, 72);         // #DFB848

    public static final Color AMBER = new Color(201, 122, 43);        // #C97A2B
    public static final Color SAND_SOFT = new Color(254, 243, 226);   // #FEF3E2
    public static final Color RED = new Color(200, 51, 51);           // #C83333
    public static final Color ROSE_SOFT = new Color(253, 236, 236);   // #FDECEC
    public static final Color SLATE_SOFT = new Color(243, 244, 246);  // #F3F4F6

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_H2 = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);

    private Theme() {}

    public static void setup() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
        UIManager.put("Label.font", FONT_BODY);
        UIManager.put("TextField.font", FONT_BODY);
        UIManager.put("PasswordField.font", FONT_BODY);
        UIManager.put("Table.font", FONT_BODY);
        UIManager.put("TableHeader.font", new Font("Segoe UI", Font.BOLD, 11));
    }

    public static ImageIcon loadLogo(int width, int height) {
        String[] paths = {
                "assets/csu_logo.png",
                "../assets/csu_logo.png",
                "C:/Users/Nicole/.gemini/antigravity/scratch/CampusLibrarySystem/assets/csu_logo.png"
        };
        for (String path : paths) {
            File f = new File(path);
            if (f.exists()) {
                try {
                    BufferedImage src = ImageIO.read(f);
                    BufferedImage scaled = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
                    Graphics2D g2 = scaled.createGraphics();
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                    g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.drawImage(src, 0, 0, width, height, null);
                    g2.dispose();
                    return new ImageIcon(scaled);
                } catch (Exception ignored) {}
            }
        }
        return null;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setForeground(TEXT);
        table.setBackground(WHITE);
        table.setRowHeight(40);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(241, 243, 245));
        table.setSelectionBackground(new Color(243, 249, 245));
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader h = table.getTableHeader();
        h.setFont(new Font("Segoe UI", Font.BOLD, 11));
        h.setBackground(WHITE);
        h.setForeground(MUTED);
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(0, 34));
        h.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel,
                                                           boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                setBackground(sel ? new Color(243, 249, 245) : WHITE);
                setForeground(TEXT);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return this;
            }
        });
    }

    public static JScrollPane wrapTable(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(WHITE);
        return sp;
    }

    public static JPanel fieldGroup(String label, JComponent input) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(FONT_BOLD);
        lbl.setForeground(TEXT);
        p.add(lbl, BorderLayout.NORTH);
        p.add(input, BorderLayout.CENTER);
        return p;
    }

    public static RoundButton primaryBtn(String text) {
        return new RoundButton(text, GREEN, WHITE, GREEN_HOVER);
    }

    public static RoundButton pillBtn(String text, boolean active) {
        return active
                ? new RoundButton(text, GREEN, WHITE, GREEN_HOVER)
                : new RoundButton(text, SLATE_SOFT, TEXT, new Color(229, 231, 235));
    }

    public static void saved(Component parent, String detail) {
        String msg = "Successful Save" + (detail != null && !detail.isEmpty() ? "\n\n" + detail : "");
        JOptionPane.showMessageDialog(parent, msg, "Successful Save", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Notice", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    // Page title + gray subtitle used at the top of every page
    public static JPanel pageTitle(String title, String subtitle) {
        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 2));
        titles.setOpaque(false);
        JLabel h1 = new JLabel(title);
        h1.setFont(FONT_TITLE);
        h1.setForeground(TEXT);
        JLabel sub = new JLabel(subtitle);
        sub.setFont(FONT_SMALL);
        sub.setForeground(MUTED);
        titles.add(h1);
        titles.add(sub);
        return titles;
    }

    // Small bold heading inside a card
    public static JLabel cardTitle(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_H2);
        lbl.setForeground(TEXT);
        return lbl;
    }

    // Table model whose cells can't be typed into
    public static javax.swing.table.DefaultTableModel readOnlyModel(String... columns) {
        return new javax.swing.table.DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    // Green = good, red = problem, amber = waiting (used by the status pills)
    public static Color statusColor(String status) {
        String s = status == null ? "" : status;
        if (s.equals("Available") || s.equals("On time") || s.equals("Cleared")
                || s.equals("Paid") || s.equals("Ready")) return GREEN;
        if (s.equals("Overdue") || s.equals("Blocked") || s.equals("Unpaid")) return RED;
        return AMBER;
    }

    public static Color statusSoftColor(String status) {
        Color c = statusColor(status);
        if (c == GREEN) return MINT;
        if (c == RED) return ROSE_SOFT;
        return SAND_SOFT;
    }

    // Rounded white card matching Figures 2-4
    public static class RoundCard extends JPanel {
        public RoundCard(LayoutManager layout, int padV, int padH) {
            super(layout);
            setOpaque(false);
            setBorder(new EmptyBorder(padV, padH, padV, padH));
        }

        public RoundCard(LayoutManager layout) {
            this(layout, 16, 18);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(WHITE);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 14, 14));
            g2.setColor(BORDER);
            g2.draw(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 14, 14));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Smooth rounded button
    public static class RoundButton extends JButton {
        private Color bg;
        private Color hover;

        public RoundButton(String text, Color bg, Color fg, Color hover) {
            super(text);
            this.bg = bg;
            this.hover = hover;
            setForeground(fg);
            setFont(FONT_BOLD);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(8, 16, 8, 16));
        }

        public void setPillStyle(boolean active) {
            this.bg = active ? GREEN : SLATE_SOFT;
            this.hover = active ? GREEN_HOVER : new Color(229, 231, 235);
            setForeground(active ? WHITE : TEXT);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor((getModel().isRollover() || getModel().isPressed()) ? hover : bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Dark Forest Green Sidebar Navigation Item (Figures 2-4)
    public static class DarkNavButton extends JButton {
        private final String iconKind; // "dashboard", "catalog", "borrowed", "students", "clearance", "librarians", "reports"
        private boolean active;

        public DarkNavButton(String text, String iconKind) {
            super(text);
            this.iconKind = iconKind;
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(FONT_BOLD);
            setForeground(new Color(209, 223, 214));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 38, 10, 14));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        public void setActive(boolean active) {
            this.active = active;
            setForeground(active ? WHITE : new Color(195, 212, 201));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) {
                g2.setColor(FOREST_ACTIVE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            } else if (getModel().isRollover()) {
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            }
            // Left small vector icon
            g2.setColor(active ? WHITE : new Color(180, 202, 188));
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int ix = 14, iy = getHeight() / 2;
            if ("dashboard".equals(iconKind)) {
                g2.drawRect(ix, iy - 6, 5, 5);
                g2.drawRect(ix + 7, iy - 6, 5, 5);
                g2.drawRect(ix, iy + 1, 5, 5);
                g2.drawRect(ix + 7, iy + 1, 5, 5);
            } else if ("catalog".equals(iconKind)) {
                g2.drawRoundRect(ix + 1, iy - 6, 10, 12, 2, 2);
                g2.drawLine(ix + 4, iy - 2, ix + 8, iy - 2);
                g2.drawLine(ix + 4, iy + 2, ix + 8, iy + 2);
            } else if ("students".equals(iconKind)) {
                g2.drawOval(ix + 3, iy - 7, 6, 6);
                g2.drawArc(ix, iy, 12, 10, 0, 180);
            } else if ("librarians".equals(iconKind)) {
                g2.drawOval(ix, iy - 6, 5, 5);
                g2.drawOval(ix + 7, iy - 6, 5, 5);
                g2.drawArc(ix - 2, iy + 1, 9, 8, 0, 180);
                g2.drawArc(ix + 5, iy + 1, 9, 8, 0, 180);
            } else if ("clearance".equals(iconKind)) {
                g2.drawRoundRect(ix + 1, iy - 6, 10, 12, 3, 3);
                g2.drawLine(ix + 3, iy, ix + 5, iy + 2);
                g2.drawLine(ix + 5, iy + 2, ix + 9, iy - 3);
            } else if ("reports".equals(iconKind)) {
                g2.drawLine(ix + 2, iy + 6, ix + 2, iy);
                g2.drawLine(ix + 6, iy + 6, ix + 6, iy - 6);
                g2.drawLine(ix + 10, iy + 6, ix + 10, iy - 3);
            } else {
                g2.drawLine(ix + 1, iy - 4, ix + 11, iy - 4);
                g2.drawLine(ix + 1, iy, ix + 11, iy);
                g2.drawLine(ix + 1, iy + 4, ix + 8, iy + 4);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Ring Gauge matching Figure 2 Dashboard ("Total Library Books", "Available Books", "Borrowed Books")
    public static class RingGauge extends JPanel {
        private int value;
        private int total;
        private String innerSub = "";
        private final String label;
        private final Color ringColor;

        public RingGauge(String label, Color ringColor) {
            this.label = label;
            this.ringColor = ringColor;
            setOpaque(false);
            setPreferredSize(new Dimension(142, 138));
        }

        public void setValues(int value, int total, String innerSub) {
            this.value = value;
            this.total = Math.max(1, total);
            this.innerSub = innerSub;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int size = 86;
            int x = (getWidth() - size) / 2;
            int y = 6;
            float stroke = 7.5f;

            // Background track
            g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(229, 231, 235));
            g2.draw(new Arc2D.Double(x, y, size, size, 0, 360, Arc2D.OPEN));

            // Progress arc
            double angle = -360.0 * Math.min(1.0, (double) value / total);
            g2.setColor(ringColor);
            g2.draw(new Arc2D.Double(x, y, size, size, 90, angle, Arc2D.OPEN));

            // Center number + subtitle
            g2.setColor(TEXT);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
            String numStr = String.valueOf(value);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(numStr, x + (size - fm.stringWidth(numStr)) / 2, y + 43);

            g2.setColor(MUTED);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            FontMetrics fmSub = g2.getFontMetrics();
            g2.drawString(innerSub, x + (size - fmSub.stringWidth(innerSub)) / 2, y + 59);

            // Bottom label
            g2.setColor(MUTED);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            FontMetrics fmLbl = g2.getFontMetrics();
            g2.drawString(label, (getWidth() - fmLbl.stringWidth(label)) / 2, y + size + 24);
            g2.dispose();
        }
    }

    // Rounded search input with placeholder
    public static class SearchField extends JPanel {
        private final JTextField field;
        private final String placeholder;
        private boolean focused;

        public SearchField(String placeholder, int width) {
            this.placeholder = placeholder;
            setLayout(new BorderLayout(6, 0));
            setOpaque(false);
            setBorder(new EmptyBorder(4, 12, 4, 12));
            setPreferredSize(new Dimension(width, 36));
            setMaximumSize(new Dimension(width, 36));

            field = new JTextField() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    if (getText().isEmpty()) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                        g2.setFont(FONT_SMALL);
                        g2.setColor(new Color(156, 163, 175));
                        FontMetrics fm = g2.getFontMetrics();
                        int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                        g2.drawString(SearchField.this.placeholder, 2, y);
                        g2.dispose();
                    }
                }
            };
            field.setBorder(null);
            field.setOpaque(false);
            field.setFont(FONT_SMALL);
            field.setForeground(TEXT);
            field.addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { focused = true; repaint(); }
                @Override public void focusLost(FocusEvent e) { focused = false; repaint(); }
            });
            add(field, BorderLayout.CENTER);
        }

        public JTextField getField() { return field; }
        public String getText() { return field.getText(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.setColor(focused ? GREEN : BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Login screen input with vector person/lock icon + password eye toggle
    public static class IconField extends JPanel {
        private final boolean isPassword;
        private final String placeholder;
        private final JTextField textField;
        private final JPasswordField passField;
        private boolean focused;
        private boolean revealed;

        public IconField(boolean isPassword, String placeholder) {
            this.isPassword = isPassword;
            this.placeholder = placeholder;
            setLayout(new BorderLayout(8, 0));
            setOpaque(false);
            setBorder(new EmptyBorder(4, 12, 4, 10));
            setPreferredSize(new Dimension(340, 44));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

            JLabel leftIcon = new JLabel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(75, 85, 99));
                    g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int cx = getWidth() / 2, cy = getHeight() / 2;
                    if (!isPassword) {
                        g2.drawOval(cx - 4, cy - 8, 8, 8);
                        g2.drawArc(cx - 7, cy + 1, 14, 10, 0, 180);
                    } else {
                        g2.drawRoundRect(cx - 6, cy - 1, 12, 9, 3, 3);
                        g2.drawArc(cx - 4, cy - 7, 8, 9, 0, 180);
                        g2.fillOval(cx - 1, cy + 2, 3, 3);
                    }
                    g2.dispose();
                }
            };
            leftIcon.setPreferredSize(new Dimension(22, 24));
            add(leftIcon, BorderLayout.WEST);

            if (isPassword) {
                passField = new JPasswordField() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        super.paintComponent(g);
                        if (getPassword().length == 0) paintPlaceholder(g, this);
                    }
                };
                textField = null;
                setupInnerField(passField);
                add(passField, BorderLayout.CENTER);

                JButton eyeBtn = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(new Color(107, 114, 128));
                        g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        int cx = getWidth() / 2, cy = getHeight() / 2;
                        g2.drawArc(cx - 8, cy - 5, 16, 10, 0, 180);
                        g2.drawArc(cx - 8, cy - 5, 16, 10, 180, 180);
                        g2.drawOval(cx - 2, cy - 2, 4, 4);
                        if (!revealed) g2.drawLine(cx - 7, cy - 6, cx + 7, cy + 6);
                        g2.dispose();
                    }
                };
                eyeBtn.setPreferredSize(new Dimension(26, 24));
                eyeBtn.setContentAreaFilled(false);
                eyeBtn.setBorderPainted(false);
                eyeBtn.setFocusPainted(false);
                eyeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                eyeBtn.addActionListener(e -> {
                    revealed = !revealed;
                    passField.setEchoChar(revealed ? (char) 0 : '\u2022');
                    eyeBtn.repaint();
                });
                add(eyeBtn, BorderLayout.EAST);
            } else {
                passField = null;
                textField = new JTextField() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        super.paintComponent(g);
                        if (getText().isEmpty()) paintPlaceholder(g, this);
                    }
                };
                setupInnerField(textField);
                add(textField, BorderLayout.CENTER);
            }
        }

        private void setupInnerField(JTextField f) {
            f.setBorder(null);
            f.setOpaque(false);
            f.setFont(FONT_BODY);
            f.setForeground(TEXT);
            f.addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { focused = true; repaint(); }
                @Override public void focusLost(FocusEvent e) { focused = false; repaint(); }
            });
        }

        private void paintPlaceholder(Graphics g, JTextField f) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(FONT_BODY);
            g2.setColor(new Color(156, 163, 175));
            FontMetrics fm = g2.getFontMetrics();
            int y = (f.getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(placeholder, 2, y);
            g2.dispose();
        }

        public String getValue() {
            return isPassword ? new String(passField.getPassword()) : textField.getText();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.setColor(focused ? GREEN : new Color(209, 213, 219));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Plain rounded text input for Add/Edit Book modal
    public static class RoundInput extends JTextField {
        private boolean focused;

        public RoundInput(int cols) {
            super(cols);
            setOpaque(false);
            setFont(FONT_BODY);
            setForeground(TEXT);
            setBorder(new EmptyBorder(8, 12, 8, 12));
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { focused = true; repaint(); }
                @Override public void focusLost(FocusEvent e) { focused = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isEditable() ? WHITE : BG);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            g2.setColor(focused ? GREEN : BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Pill Status Renderer: "Available"/"Cleared" green, "Borrowed"/"Pending" sand, "Overdue"/"Blocked" rose
    public static class StatusPillRenderer extends DefaultTableCellRenderer {
        private Color pillBg = MINT;
        private Color pillFg = GREEN;
        private boolean sel;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object val, boolean isSelected,
                                                       boolean hasFocus, int row, int col) {
            super.getTableCellRendererComponent(t, val, isSelected, hasFocus, row, col);
            this.sel = isSelected;
            String status = val == null ? "" : val.toString();
            pillBg = statusSoftColor(status);
            pillFg = statusColor(status);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            setForeground(pillFg);
            setOpaque(false);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(sel ? new Color(243, 249, 245) : WHITE);
            g2.fillRect(0, 0, getWidth(), getHeight());
            int pw = 76, ph = 22;
            int px = (getWidth() - pw) / 2, py = (getHeight() - ph) / 2;
            g2.setColor(pillBg);
            g2.fillRoundRect(px, py, pw, ph, 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Dot Status Renderer matching Figure 2 Dashboard ("• Available", "• Borrowed")
    public static class StatusDotRenderer extends DefaultTableCellRenderer {
        private Color dotColor = GREEN;
        private boolean sel;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object val, boolean isSelected,
                                                       boolean hasFocus, int row, int col) {
            super.getTableCellRendererComponent(t, val, isSelected, hasFocus, row, col);
            this.sel = isSelected;
            boolean avail = val != null && "Available".equalsIgnoreCase(val.toString());
            dotColor = avail ? GREEN : AMBER;
            setFont(FONT_SMALL);
            setForeground(dotColor);
            setBorder(new EmptyBorder(0, 22, 0, 8));
            setOpaque(false);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(sel ? new Color(243, 249, 245) : WHITE);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(dotColor);
            g2.fillOval(10, (getHeight() - 6) / 2, 6, 6);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Renders inline two-action mini-buttons inside a table cell (e.g. "Edit" | "Remove" or "Check" | "Borrow")
    public static class TwoActionRenderer extends DefaultTableCellRenderer {
        private final String leftText;
        private final String rightText;
        private final boolean pillBorder;

        public TwoActionRenderer(String leftText, String rightText, boolean pillBorder) {
            this.leftText = leftText;
            this.rightText = rightText;
            this.pillBorder = pillBorder;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object val, boolean isSelected,
                                                       boolean hasFocus, int row, int col) {
            boolean avail = val == null || Boolean.TRUE.equals(val);
            JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 8));
            p.setBackground(isSelected ? new Color(243, 249, 245) : WHITE);
            p.add(miniLabel(leftText, GREEN, true));
            if ("Remove".equals(rightText)) {
                p.add(miniLabel(rightText, avail ? RED : new Color(185, 190, 198), avail));
            } else {
                p.add(miniLabel(rightText, avail ? GREEN : new Color(185, 190, 198), avail));
            }
            return p;
        }

        private JLabel miniLabel(String txt, Color fg, boolean enabled) {
            JLabel l = new JLabel(txt, SwingConstants.CENTER) {
                @Override
                protected void paintComponent(Graphics g) {
                    if (pillBorder) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(WHITE);
                        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 6, 6);
                        g2.setColor(enabled ? BORDER : new Color(241, 243, 245));
                        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 6, 6);
                        g2.dispose();
                    }
                    super.paintComponent(g);
                }
            };
            l.setFont(new Font("Segoe UI", Font.BOLD, 11));
            l.setForeground(fg);
            l.setPreferredSize(new Dimension(56, 23));
            return l;
        }
    }

    // Renders single inline pill button ("Return")
    public static class SingleActionRenderer extends DefaultTableCellRenderer {
        private final String label;

        public SingleActionRenderer(String label) {
            this.label = label;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object val, boolean isSelected,
                                                       boolean hasFocus, int row, int col) {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8));
            p.setBackground(isSelected ? new Color(243, 249, 245) : WHITE);
            JLabel l = new JLabel(label, SwingConstants.CENTER) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(MINT);
                    g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 6, 6);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            l.setFont(new Font("Segoe UI", Font.BOLD, 11));
            l.setForeground(GREEN);
            l.setPreferredSize(new Dimension(64, 23));
            p.add(l);
            return p;
        }
    }
}
