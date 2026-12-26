package ui;

import model.MaintenanceRecord;
import model.ProblemReport;
import model.RepairAssignment;
import model.Resident;
import model.User;
import service.AppContext;

import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;
import java.awt.Dimension;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Small helpers used by all screens, so the same code is not written five times.
public final class UiUtil {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // What the resident sees for severity 1 to 5 (the program stores only the number)
    public static final String[] SEVERITY_CHOICES = {
        "1 - Minor: small drip, water is still available",
        "2 - Low: slow leak or weak pressure, daily use not blocked",
        "3 - Moderate: water comes and goes, several homes affected",
        "4 - Serious: no water for many hours, or a large leak",
        "5 - Critical: burst pipe, flooding, or no water for a day or more"
    };
    private static final String[] SEVERITY_NAMES = {"Minor", "Low", "Moderate", "Serious", "Critical"};

    private UiUtil() {
    }

    // short form for tables, for example "5 - Critical"
    public static String severityName(int severity) {
        if (severity < 1 || severity > SEVERITY_NAMES.length) {
            return String.valueOf(severity);
        }
        return severity + " - " + SEVERITY_NAMES[severity - 1];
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

    // asks for the old and the new password; returns true if the password was changed
    public static boolean changePassword(Component parent, User user) {
        JPasswordField oldField = new JPasswordField();
        JPasswordField newField = new JPasswordField();
        JPasswordField againField = new JPasswordField();
        Object[] fields = {"Old password:", oldField,
                           "New password (at least 4 characters):", newField,
                           "New password again:", againField};
        int answer = JOptionPane.showConfirmDialog(parent, fields, "Change password",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return false;
        }
        String newPassword = new String(newField.getPassword());
        if (!newPassword.equals(new String(againField.getPassword()))) {
            error(parent, "The two new passwords are not the same.");
            return false;
        }
        try {
            if (!user.changePassword(new String(oldField.getPassword()), newPassword)) {
                error(parent, "The old password is wrong.");
                return false;
            }
        } catch (IllegalArgumentException ex) {
            error(parent, ex.getMessage());
            return false;
        }
        info(parent, "Your password was changed.");
        return true;
    }

    // first part of a report text: the data of the report
    private static String reportLines(ProblemReport r) {
        StringBuilder sb = new StringBuilder();
        sb.append("Report #").append(r.getReportId()).append("\n");
        sb.append("Location: ").append(r.getLocation()).append("\n");
        sb.append("Type: ").append(r.getType()).append("   Severity: ")
          .append(severityName(r.getSeverity()))
          .append("   Homes affected: ").append(r.getAffectedHouseholds()).append("\n");
        sb.append("Reported: ").append(format(r.getReportedAt())).append("\n");
        sb.append("Status: ").append(r.getStatus()).append("\n");
        return sb.toString();
    }

    // last part of a report text: the worker and the maintenance notes
    private static String workLines(ProblemReport r) {
        StringBuilder sb = new StringBuilder();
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

    // text about one report: its data, its worker and its maintenance notes
    // (used by residents: it does NOT show anybody's contact details)
    public static String describe(ProblemReport r) {
        return reportLines(r) + workLines(r);
    }

    // the same text, plus who reported the problem and how to reach them.
    // Only for staff: the administrator, and the worker who has the job.
    public static String describeForStaff(ProblemReport r, AppContext ctx) {
        StringBuilder contact = new StringBuilder("\nReported by: ");
        User reporter = ctx.getUserManager().findById(r.getResidentId());
        if (reporter instanceof Resident) {
            Resident resident = (Resident) reporter;
            contact.append(resident.getName()).append(" (").append(resident.getId()).append(")\n");
            contact.append("Phone: ").append(orDash(resident.getPhoneNumber())).append("\n");
            contact.append("Area: ").append(orDash(resident.getAddress())).append("\n");
        } else {
            contact.append("unknown (").append(r.getResidentId()).append(")\n");
        }
        return reportLines(r) + contact + workLines(r);
    }

    private static String orDash(String text) {
        return text == null || text.isEmpty() ? "-" : text;
    }
}
