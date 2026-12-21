package ui;
import model.MaintenanceRecord;
import model.ProblemReport;
import model.RepairAssignment;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;
import java.awt.Dimension;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class UiUtil {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private UiUtil() {
    }
    // a table model whose cells cannot be edited by typing
    public static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
    public static String format(LocalDateTime time) {
        return time == null ? "-" : FORMAT.format(time);
    }
    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }
    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Problem", JOptionPane.WARNING_MESSAGE);
    }
    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Please confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
    // shows a longer text in a scrollable box
    public static void showText(Component parent, String title, String text) {
        JTextArea area = new JTextArea(text, 12, 44);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(480, 240));
        JOptionPane.showMessageDialog(parent, scroll, title, JOptionPane.PLAIN_MESSAGE);
    }
    // text about one report: its data, its worker and its maintenance notes
    public static String describe(ProblemReport r) {
        StringBuilder sb = new StringBuilder();
        sb.append("Report #").append(r.getReportId()).append("\n");
        sb.append("Location: ").append(r.getLocation()).append("\n");
        sb.append("Type: ").append(r.getType()).append("   Severity: ").append(r.getSeverity())
                .append("   Homes affected: ").append(r.getAffectedHouseholds()).append("\n");
        sb.append("Reported: ").append(format(r.getReportedAt())).append("\n");
        sb.append("Status: ").append(r.getStatus()).append("\n");
        RepairAssignment a = r.getAssignment();
        if (a == null) {
            sb.append("\nNo worker assigned yet.");
        } else {
            sb.append("\nWorker: ").append(a.getWorkerId()).append(" (assigned ")
                    .append(format(a.getAssignedAt())).append(")\n");
            for (MaintenanceRecord m : a.getRecords()) {
                sb.append("  - ").append(format(m.getDate())).append("  ")
                        .append(m.getNote()).append("\n");
            }
        }
        return sb.toString();
    }
}
