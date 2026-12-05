package ui.common;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Small helpers shared by every screen: message dialogs, table styling
 * and date formatting.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public final class Ui {

    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("MMM d, HH:mm");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MMM d, yyyy");

    private Ui() {
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "SnowLink", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void warn(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Please check", JOptionPane.WARNING_MESSAGE);
    }

    public static void error(Component parent, Exception e) {
        JOptionPane.showMessageDialog(parent, "Something went wrong:\n" + e.getMessage(), "Error",
                JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String question) {
        return JOptionPane.showConfirmDialog(parent, question, "Please confirm", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public static String dateTime(LocalDateTime t) {
        return t == null ? "" : DATE_TIME.format(t);
    }

    public static String date(LocalDate d) {
        return d == null ? "" : DATE.format(d);
    }

    public static String nz(String s) {
        return s == null ? "" : s;
    }

    /**
     * Replaces the rows of a table.
     *
     * @param table the table
     * @param rows  the new rows
     */
    public static void setRows(JTable table, List<Object[]> rows) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        for (Object[] row : rows) {
            model.addRow(row);
        }
    }

    /**
     * Fills a combo box with a placeholder followed by the given items.
     *
     * @param box         the combo box
     * @param placeholder first entry, e.g. "-- Select ward --"
     * @param items       the items (their toString() is shown)
     */
    public static void fill(JComboBox<String> box, String placeholder, List<?> items) {
        box.removeAllItems();
        box.addItem(placeholder);
        for (Object o : items) {
            box.addItem(o.toString());
        }
    }

    /**
     * Applies the SnowLink table look: bold header, no column dragging, and
     * a coloured badge for the status column.
     *
     * @param table        the table
     * @param statusColumn index of the status column, or -1
     */
    public static void style(JTable table, int statusColumn) {
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD));
        table.setAutoCreateRowSorter(false);
        if (statusColumn >= 0) {
            table.getColumnModel().getColumn(statusColumn).setCellRenderer(new StatusRenderer());
        }
    }

    /** Colours a status cell so the stage of each request is easy to see. */
    private static final class StatusRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus,
                int row, int column) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, selected, focus, row, column);
            l.setHorizontalAlignment(SwingConstants.CENTER);
            l.setFont(l.getFont().deriveFont(Font.BOLD));
            if (!selected) {
                l.setForeground(colorFor(String.valueOf(value)));
            }
            return l;
        }
    }

    /**
     * @param status a status or priority name
     * @return the colour used for it
     */
    public static Color colorFor(String status) {
        return switch (status) {
            case "SUBMITTED", "MEDIUM", "AVAILABLE" -> new Color(30, 100, 200);
            case "APPROVED", "ASSIGNED", "IN_SERVICE" -> new Color(150, 90, 0);
            case "IN_PROGRESS", "HIGH" -> new Color(205, 110, 0);
            case "COMPLETED" -> new Color(0, 130, 120);
            case "VERIFIED", "RESOLVED", "LOW" -> new Color(30, 140, 60);
            case "REJECTED", "EMERGENCY", "MAINTENANCE" -> new Color(190, 30, 45);
            default -> Color.DARK_GRAY;
        };
    }
}
