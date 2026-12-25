package ui;
import model.ProblemReport;
import model.ProblemType;
import model.Resident;
import service.AppContext;
import service.DuplicateReportException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

public class ResidentPanel extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final Resident resident;

    private final JTextField locationField = new JTextField(16);
    private final JComboBox<ProblemType> typeBox = new JComboBox<>(ProblemType.values());
    private final JComboBox<String> severityBox = new JComboBox<>(UiUtil.SEVERITY_CHOICES);
    private final JSpinner householdsSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10000, 1));

    private final DefaultTableModel tableModel = UiUtil.readOnlyModel(
            "ID", "Location", "Type", "Severity", "Homes", "Reported", "Status", "Worker");
    private final JTable table = new JTable(tableModel);
    private final JTextArea detailsArea = new JTextArea(7, 40);
    private List<ProblemReport> shown = new ArrayList<>();

    public ResidentPanel(AppContext ctx, Resident resident) {
        this.ctx = ctx;
        this.resident = resident;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // report form (two rows)
        JPanel form = new JPanel(new GridLayout(2, 1));
        form.setBorder(BorderFactory.createTitledBorder("Report a water problem"));
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row1.add(new JLabel("Location:"));
        row1.add(locationField);
        row1.add(new JLabel("Problem:"));
        row1.add(typeBox);
        row1.add(new JLabel("Homes affected:"));
        row1.add(householdsSpinner);
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row2.add(new JLabel("How serious? (5 = most serious):"));
        severityBox.setSelectedIndex(2);                 // start with "3 - Moderate"
        row2.add(severityBox);
        JButton submit = new JButton("Submit report");
        row2.add(submit);
        form.add(row1);
        form.add(row2);
        add(form, BorderLayout.NORTH);

        // my reports
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(BorderFactory.createTitledBorder("My reports"));
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        JButton refreshButton = new JButton("Refresh");
        center.add(refreshButton, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        // repair details of the selected report
        detailsArea.setEditable(false);
        JPanel south = new JPanel(new BorderLayout());
        south.setBorder(BorderFactory.createTitledBorder("Repair details (select a report)"));
        south.add(new JScrollPane(detailsArea), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        submit.addActionListener(e -> submitReport());
        refreshButton.addActionListener(e -> refresh());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showDetails();
            }
        });
        refresh();
    }

    private void submitReport() {
        String location = locationField.getText();
        ProblemType type = (ProblemType) typeBox.getSelectedItem();
        int severity = severityBox.getSelectedIndex() + 1;      // 1 to 5
        int homes = (Integer) householdsSpinner.getValue();

        try {
            ProblemReport report;
            try {
                report = ctx.getReportService().submitReport(
                        resident.getId(), location, type, severity, homes);
            } catch (DuplicateReportException ex) {
                ProblemReport old = ex.getExisting();
                boolean again = UiUtil.confirm(this, "A similar report already exists (#"
                        + old.getReportId() + ", status " + old.getStatus()
                        + ").\nDo you still want to submit yours?");
                if (!again) {
                    return;
                }
                report = ctx.getReportService().submitReport(
                        resident.getId(), location, type, severity, homes, true);
            }
            ctx.save();
            locationField.setText("");
            refresh();
            UiUtil.info(this, "Report #" + report.getReportId() + " was submitted.");
        } catch (IllegalArgumentException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }

    private void showDetails() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.size()) {
            detailsArea.setText("");
            return;
        }
        detailsArea.setText(UiUtil.describe(shown.get(row)));
        detailsArea.setCaretPosition(0);
    }

    @Override
    public void refresh() {
        int selectedId = -1;
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0 && selectedRow < shown.size()) {
            selectedId = shown.get(selectedRow).getReportId();  // remember the selected report
        }
        shown = ctx.getReportService().getReportsByResident(resident.getId());
        tableModel.setRowCount(0);
        for (ProblemReport r : shown) {
            String worker = r.getAssignment() == null ? "-" : r.getAssignment().getWorkerId();
            tableModel.addRow(new Object[]{r.getReportId(), r.getLocation(), r.getType(),
                    UiUtil.severityName(r.getSeverity()), r.getAffectedHouseholds(),
                    UiUtil.format(r.getReportedAt()),
                    r.getStatus(), worker});
        }
        detailsArea.setText("");
        for (int i = 0; i < shown.size(); i++) {                // select the same report again
            if (shown.get(i).getReportId() == selectedId) {
                table.setRowSelectionInterval(i, i);
                break;
            }
        }
    }
}
