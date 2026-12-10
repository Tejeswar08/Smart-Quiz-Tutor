package frontend;

import backend.*;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.LayoutManager;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Classic look: navy and gold on ivory, serif headings.
 * All colours, fonts and small UI helpers live here (GUI only, no logic).
 * Change the constants below to restyle the whole program.
 */
public class Theme {
    // ---- colours ----
    public static final Color NAVY = new Color(24, 43, 77);
    public static final Color GOLD = new Color(176, 141, 48);
    public static final Color IVORY = new Color(250, 246, 238);
    public static final Color CARD = Color.WHITE;
    public static final Color LINE = new Color(214, 205, 186);
    public static final Color LINE_SOFT = new Color(232, 226, 210);
    public static final Color TEXT = new Color(40, 40, 52);
    public static final Color MUTED = new Color(112, 106, 96);
    public static final Color BURGUNDY = new Color(128, 32, 48);
    public static final Color GREEN = new Color(46, 107, 69);
    public static final Color SLATE = new Color(96, 108, 128);
    public static final Color GOOD_BG = new Color(226, 240, 230);
    public static final Color BAD_BG = new Color(246, 226, 226);
    public static final Color SELECT_BG = new Color(252, 243, 218);
    public static final Color STRIPE = new Color(247, 242, 232);

    // ---- fonts (Georgia if installed, otherwise the default serif) ----
    private static final String SERIF = pickFont("Georgia", "Serif");
    public static final Font TITLE = new Font(SERIF, Font.BOLD, 26);
    public static final Font HEADING = new Font(SERIF, Font.BOLD, 20);
    public static final Font SECTION = new Font(SERIF, Font.BOLD, 15);
    public static final Font QUESTION = new Font(SERIF, Font.PLAIN, 19);
    public static final Font SUBTITLE = new Font(SERIF, Font.ITALIC, 14);
    public static final Font BODY = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font BOLD = new Font("SansSerif", Font.BOLD, 14);
    public static final Font OPTION = new Font("SansSerif", Font.PLAIN, 15);

    private static String pickFont(String preferred, String fallback) {
        String[] names = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();
        for (int i = 0; i < names.length; i++) {
            if (names[i].equals(preferred)) {
                return preferred;
            }
        }
        return fallback;
    }

    /** Call once at start-up: styles the pop-up dialogs. */
    public static void install() {
        UIManager.put("OptionPane.messageFont", BODY);
        UIManager.put("OptionPane.buttonFont", BOLD);
    }

    // ---- building blocks ----

    public static JButton button(String text, Color background) {
        return new ClassicButton(text, background);
    }

    /** Navy banner with a gold rule underneath. */
    public static JPanel header(String title, String subtitle) {
        JPanel inner = new JPanel(new java.awt.BorderLayout(0, 4));
        inner.setBackground(NAVY);
        inner.setBorder(new EmptyBorder(20, 30, 18, 30));
        JLabel t = new JLabel(title);
        t.setFont(TITLE);
        t.setForeground(Color.WHITE);
        inner.add(t, java.awt.BorderLayout.NORTH);
        if (subtitle != null) {
            JLabel s = new JLabel(subtitle);
            s.setFont(SUBTITLE);
            s.setForeground(new Color(222, 200, 140));
            inner.add(s, java.awt.BorderLayout.SOUTH);
        }
        JPanel rule = new JPanel();
        rule.setBackground(GOLD);
        rule.setPreferredSize(new Dimension(10, 4));

        JPanel wrap = new JPanel(new java.awt.BorderLayout());
        wrap.add(inner, java.awt.BorderLayout.CENTER);
        wrap.add(rule, java.awt.BorderLayout.SOUTH);
        return wrap;
    }

    /** Ivory page background with padding. */
    public static JPanel page(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(IVORY);
        p.setBorder(new EmptyBorder(22, 28, 22, 28));
        return p;
    }

    /** White card with a thin warm border. */
    public static JPanel card(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(LINE, 1), new EmptyBorder(22, 26, 22, 26)));
        return p;
    }

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BOLD);
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BODY);
        l.setForeground(MUTED);
        return l;
    }

    public static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(HEADING);
        l.setForeground(NAVY);
        return l;
    }

    public static void styleField(JTextField f) {
        f.setFont(BODY);
        f.setForeground(TEXT);
        f.setBackground(Color.WHITE);
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(LINE, 1), new EmptyBorder(7, 10, 7, 10)));
    }

    public static JTextArea textArea(int rows) {
        JTextArea a = new JTextArea(rows, 30);
        a.setFont(BODY);
        a.setForeground(TEXT);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setBorder(new EmptyBorder(8, 10, 8, 10));
        return a;
    }

    public static JScrollPane scroll(Component c) {
        JScrollPane s = new JScrollPane(c);
        s.setBorder(new LineBorder(LINE, 1));
        s.getViewport().setBackground(CARD);
        return s;
    }

    public static Border titled(String title) {
        TitledBorder tb = BorderFactory.createTitledBorder(new LineBorder(LINE, 1),
                " " + title + " ", TitledBorder.LEFT, TitledBorder.TOP, SECTION, NAVY);
        return BorderFactory.createCompoundBorder(tb, new EmptyBorder(8, 12, 12, 12));
    }

    public static Border optionBorder(Color colour) {
        return BorderFactory.createCompoundBorder(
                new LineBorder(colour, 2), new EmptyBorder(10, 14, 10, 14));
    }

    /** Navy header, striped rows, no grid lines. */
    public static void styleTable(JTable table) {
        table.setFont(BODY);
        table.setRowHeight(30);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(SELECT_BG);
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.setDefaultRenderer(Object.class, new StripedRenderer());
        JTableHeader h = table.getTableHeader();
        h.setReorderingAllowed(false);
        h.setDefaultRenderer(new HeaderRenderer());
        h.setPreferredSize(new Dimension(h.getPreferredSize().width, 36));
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information",
                JOptionPane.INFORMATION_MESSAGE);
    }

    // ---- table renderers ----

    private static class StripedRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                       boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, false, row, col);
            setBorder(new EmptyBorder(0, 12, 0, 12));
            setFont(BODY);
            setForeground(TEXT);
            setOpaque(true);
            setBackground(sel ? SELECT_BG : (row % 2 == 0 ? CARD : STRIPE));
            return this;
        }
    }

    private static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                       boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, false, false, row, col);
            setOpaque(true);
            setBackground(NAVY);
            setForeground(Color.WHITE);
            setFont(BOLD);
            setBorder(BorderFactory.createCompoundBorder(
                    new MatteBorder(0, 0, 3, 0, GOLD), new EmptyBorder(0, 12, 0, 12)));
            return this;
        }
    }
}
