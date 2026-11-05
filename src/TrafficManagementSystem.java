import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class TrafficManagementSystem extends JFrame {
    public TrafficManagementSystem() {
        setTitle("Traffic Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 600);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Traffic Violations", new RecordsPanel(true));
        tabs.addTab("Traffic Signals", new RecordsPanel(false));
        add(tabs);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TrafficManagementSystem().setVisible(true));
    }
}

// One panel is used for both tabs because the buttons work the same way.
class RecordsPanel extends JPanel {
    private final boolean violations;
    private final String tableName;
    private final String[] columns;
    private final String[] labels;
    private final JTextField[] fields;
    private final JComboBox<String> paymentStatus;
    private final DefaultTableModel model;
    private final JTable table;

    RecordsPanel(boolean violations) {
        this.violations = violations;
        tableName = violations ? "violations" : "signals";
        columns = violations
                ? new String[]{"vehicle_number", "driver_name", "violation", "fine_amount", "payment_status"}
                : new String[]{"intersection_name", "red_seconds", "yellow_seconds", "green_seconds"};
        labels = violations
                ? new String[]{"Vehicle number", "Driver name", "Violation", "Fine amount", "Payment status"}
                : new String[]{"Intersection name", "Red (seconds)", "Yellow (seconds)", "Green (seconds)"};
        fields = new JTextField[labels.length];
        paymentStatus = new JComboBox<>(new String[]{"Unpaid", "Paid"});

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel form = new JPanel(new GridLayout(labels.length, 2, 8, 8));
        for (int i = 0; i < labels.length; i++) {
            form.add(new JLabel(labels[i]));
            if (violations && i == 4) {
                form.add(paymentStatus);
            } else {
                fields[i] = new JTextField();
                form.add(fields[i]);
            }
        }
        add(form, BorderLayout.NORTH);

        String[] headings = new String[labels.length + 1];
        headings[0] = "ID";
        System.arraycopy(labels, 0, headings, 1, labels.length);
        model = new DefaultTableModel(headings, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) fillForm();
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        addButton(buttons, "Add", e -> addRecord());
        addButton(buttons, "Update", e -> updateRecord());
        addButton(buttons, "Delete", e -> deleteRecord());
        addButton(buttons, "Clear", e -> clearForm());
        addButton(buttons, "Refresh", e -> loadRecords());
        add(buttons, BorderLayout.SOUTH);
        loadRecords();
    }

    private void addButton(JPanel panel, String text, java.awt.event.ActionListener action) {
        JButton button = new JButton(text);
        button.addActionListener(action);
        panel.add(button);
    }

    private String valueAt(int i) {
        return violations && i == 4 ? (String) paymentStatus.getSelectedItem() : fields[i].getText().trim();
    }

    private boolean validateForm() {
        for (int i = 0; i < labels.length; i++) {
            if (valueAt(i).isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter " + labels[i] + ".");
                return false;
            }
        }
        try {
            if (violations) {
                java.math.BigDecimal fine = new java.math.BigDecimal(valueAt(3));
                if (fine.signum() < 0 || fine.scale() > 2 || fine.compareTo(new java.math.BigDecimal("99999999.99")) > 0) {
                    throw new NumberFormatException();
                }
            } else {
                for (int i = 1; i < 4; i++) {
                    if (Integer.parseInt(valueAt(i)) <= 0) throw new NumberFormatException();
                }
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, violations
                    ? "Enter a valid fine from 0 to 99999999.99, with at most two decimal places."
                    : "Signal durations must be positive whole numbers.");
            return false;
        }
        return true;
    }

    private void addRecord() {
        if (!validateForm()) return;
        String placeholders = String.join(", ", java.util.Collections.nCopies(columns.length, "?"));
        String sql = "INSERT INTO " + tableName + " (" + String.join(", ", columns) + ") VALUES (" + placeholders + ")";
        try (Connection connection = Database.connect(); PreparedStatement statement = connection.prepareStatement(sql)) {
            setValues(statement);
            statement.executeUpdate();
            clearForm();
            loadRecords();
        } catch (SQLException ex) { showDatabaseError(ex); }
    }

    private void updateRecord() {
        int id = selectedId();
        if (id == -1 || !validateForm()) return;
        StringBuilder assignments = new StringBuilder();
        for (String column : columns) {
            if (assignments.length() > 0) assignments.append(", ");
            assignments.append(column).append(" = ?");
        }
        String sql = "UPDATE " + tableName + " SET " + assignments + " WHERE id = ?";
        try (Connection connection = Database.connect(); PreparedStatement statement = connection.prepareStatement(sql)) {
            setValues(statement);
            statement.setInt(columns.length + 1, id);
            if (statement.executeUpdate() == 0) JOptionPane.showMessageDialog(this, "Record was not found or nothing changed.");
            clearForm();
            loadRecords();
        } catch (SQLException ex) { showDatabaseError(ex); }
    }

    private void deleteRecord() {
        int id = selectedId();
        if (id == -1) return;
        if (JOptionPane.showConfirmDialog(this, "Delete the selected record?", "Confirm delete", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM " + tableName + " WHERE id = ?")) {
            statement.setInt(1, id);
            if (statement.executeUpdate() == 0) JOptionPane.showMessageDialog(this, "Record was not found.");
            clearForm();
            loadRecords();
        } catch (SQLException ex) { showDatabaseError(ex); }
    }

    private void setValues(PreparedStatement statement) throws SQLException {
        for (int i = 0; i < columns.length; i++) {
            if (violations && i == 3) statement.setBigDecimal(i + 1, new java.math.BigDecimal(valueAt(i)));
            else if (!violations && i > 0) statement.setInt(i + 1, Integer.parseInt(valueAt(i)));
            else statement.setString(i + 1, valueAt(i));
        }
    }

    private void loadRecords() {
        String sql = "SELECT id, " + String.join(", ", columns) + " FROM " + tableName + " ORDER BY id";
        try (Connection connection = Database.connect(); Statement statement = connection.createStatement();
             ResultSet results = statement.executeQuery(sql)) {
            model.setRowCount(0);
            while (results.next()) {
                Object[] row = new Object[columns.length + 1];
                for (int i = 0; i < row.length; i++) row[i] = results.getObject(i + 1);
                model.addRow(row);
            }
        } catch (SQLException ex) { showDatabaseError(ex); }
    }

    private int selectedId() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a record from the table first.");
            return -1;
        }
        return ((Number) model.getValueAt(row, 0)).intValue();
    }

    private void fillForm() {
        int row = table.getSelectedRow();
        for (int i = 0; i < labels.length; i++) {
            String value = String.valueOf(model.getValueAt(row, i + 1));
            if (violations && i == 4) paymentStatus.setSelectedItem(value);
            else fields[i].setText(value);
        }
    }

    private void clearForm() {
        table.clearSelection();
        for (JTextField field : fields) if (field != null) field.setText("");
        paymentStatus.setSelectedIndex(0);
    }

    private void showDatabaseError(SQLException ex) {
        JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage()
                + "\nCheck MySQL, the database setup, and your connection details.", "Database error", JOptionPane.ERROR_MESSAGE);
    }
}
