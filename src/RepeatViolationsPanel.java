import java.awt.BorderLayout;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

class RepeatViolationsPanel extends JPanel {
    static final String REPORT_SQL =
            "SELECT UPPER(TRIM(vehicle_number)) AS vehicle, COUNT(*) AS violations, "
            + "SUM(CASE WHEN payment_status = 'Unpaid' THEN 1 ELSE 0 END) AS unpaid, "
            + "SUM(CASE WHEN payment_status = 'Unpaid' THEN fine_amount ELSE 0 END) AS outstanding "
            + "FROM violations GROUP BY UPPER(TRIM(vehicle_number)) HAVING COUNT(*) >= 2 "
            + "ORDER BY violations DESC, outstanding DESC, vehicle";

    private final JLabel status = new JLabel();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Vehicle number", "Violations", "Unpaid fines", "Outstanding amount"}, 0) {
        @Override public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override public Class<?> getColumnClass(int column) {
            if (column == 0) return String.class;
            if (column == 3) return BigDecimal.class;
            return Long.class;
        }
    };

    RepeatViolationsPanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel header = new JPanel(new BorderLayout(8, 8));
        header.add(new JLabel("Vehicles with two or more recorded violations"), BorderLayout.CENTER);
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> refresh());
        header.add(refresh, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JTable table = new JTable(model);
        table.setAutoCreateRowSorter(true);
        table.setRowHeight(28);
        table.setFillsViewportHeight(true);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
    }

    void refresh() {
        model.setRowCount(0);
        try (Connection connection = Database.connect();
             Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery(REPORT_SQL)) {
            while (rows.next()) {
                model.addRow(new Object[]{rows.getString("vehicle"), rows.getLong("violations"),
                        rows.getLong("unpaid"), rows.getBigDecimal("outstanding")});
            }
            int count = model.getRowCount();
            status.setText(count == 0 ? "No vehicles have two or more violations yet."
                    : "Vehicles with repeat violations: " + count);
        } catch (SQLException ex) {
            model.setRowCount(0);
            status.setText("Could not load the report. Check MySQL and click Refresh.");
        }
    }
}
