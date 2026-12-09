package ui.common;

import java.awt.Component;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;
import util.CsvWriter;

/**
 * Asks where to save a CSV file and writes it, so any screen can offer an
 * "Export CSV" button.
 *
 * @author Sai Vardhan Simha Kavuri
 */
public final class CsvExport {

    private CsvExport() {
    }

    /**
     * Exports the rows currently shown in a table (after any filter).
     *
     * @param parent      the component the dialogs belong to
     * @param table       the table to export
     * @param defaultName suggested file name, without .csv
     */
    public static void table(Component parent, JTable table, String defaultName) {
        List<String> header = new ArrayList<>();
        for (int c = 0; c < table.getColumnCount(); c++) {
            header.add(table.getColumnName(c));
        }
        List<List<Object>> rows = new ArrayList<>();
        for (int r = 0; r < table.getRowCount(); r++) {
            List<Object> row = new ArrayList<>();
            for (int c = 0; c < table.getColumnCount(); c++) {
                row.add(table.getValueAt(r, c));
            }
            rows.add(row);
        }
        rows(parent, header, rows, defaultName);
    }

    /**
     * @param parent      the component the dialogs belong to
     * @param header      the column names
     * @param rows        the data rows
     * @param defaultName suggested file name, without .csv
     */
    public static void rows(Component parent, List<String> header, List<? extends List<?>> rows, String defaultName) {
        if (rows.isEmpty()) {
            Ui.warn(parent, "There is nothing to export.");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export to CSV");
        chooser.setFileFilter(new FileNameExtensionFilter("CSV files (*.csv)", "csv"));
        chooser.setSelectedFile(new File(defaultName + ".csv"));
        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }
        if (file.exists() && JOptionPane.showConfirmDialog(parent, file.getName() + " already exists. Replace it?",
                "Export to CSV", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            CsvWriter.write(file.toPath(), header, rows);
            Ui.info(parent, "Exported " + rows.size() + " rows to " + file.getName() + ".");
        } catch (IOException e) {
            Ui.error(parent, e);
        }
    }
}
