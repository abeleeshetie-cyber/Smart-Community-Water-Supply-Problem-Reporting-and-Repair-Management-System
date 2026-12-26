package ui;
import model.Administrator;
import model.ProblemReport;
import model.RepairWorker;
import model.Status;
import service.AppContext;
import service.PriorityCalculator;
import service.WorkerAssigner;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
public class AdminPanel extends JPanel implements Refreshable {
    private final AppContext ctx;
  private final DefaultTableModel tableModel = UiUtil.readOnlyModel("Rank", "ID", "Location",
            "Type", "Severity", "Homes", "Days open", "Score", "Urgency", "Status", "Worker");
    private final JTable table = new JTable(tableModel);
    private List<ProblemReport> shown = new ArrayList<>();
    public AdminPanel(AppContext ctx, Administrator admin) {
        this.ctx = ctx;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton refreshButton = new JButton("Refresh");
        JButton assignButton = new JButton("Assign worker");
        JButton detailsButton = new JButton("View details and notes");
        buttons.add(refreshButton);
        buttons.add(assignButton);
        buttons.add(detailsButton);
        buttons.add(new JLabel("   Most urgent report is first. Resolved reports are at the end."));
        add(buttons, BorderLayout.NORTH);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refreshButton.addActionListener(e -> refresh());
        assignButton.addActionListener(e -> assignWorker());
        detailsButton.addActionListener(e -> showDetails());
        refresh();
    }
    private ProblemReport selectedReport() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.size()) {
            UiUtil.info(this, "Please select a report in the table first.");
            return null;
        }
        return shown.get(row);
    }
    private void assignWorker() {
        ProblemReport report = selectedReport();
        if (report == null) {
            return;
        }
        if (report.getStatus() != Status.SUBMITTED) {
            UiUtil.info(this, "Only reports with status SUBMITTED can be assigned.");
            return;
        }
        WorkerAssigner assigner = ctx.getWorkerAssigner();
        List<RepairWorker> options = assigner.suggestWorkers(report);
        if (options.isEmpty()) {
            UiUtil.info(this, "No free worker with the trade '" + assigner.tradeFor(report.getType())
                    + "' at the moment.");
            return;
        }
        Object choice = JOptionPane.showInputDialog(this,
                "Choose a worker for report #" + report.getReportId()
                        + " (" + report.getLocation() + "):",
                "Assign worker", JOptionPane.QUESTION_MESSAGE, null,
                options.toArray(), options.get(0));
        if (choice == null) {
            return;
        }
        if (assigner.assign(report, (RepairWorker) choice)) {
            ctx.save();
            refresh();
        } else {
            UiUtil.error(this, "The worker could not be assigned.");
        }
    }
    private void showDetails() {
        ProblemReport report = selectedReport();
        if (report != null) {
            UiUtil.showText(this, "Report #" + report.getReportId(),
                    UiUtil.describeForStaff(report, ctx));
        }
    }
    @Override
    public void refresh() {
        int selectedId = -1;
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0 && selectedRow < shown.size()) {
 selectedId = shown.get(selectedRow).getReportId();  // remember the selected report
        }
        PriorityCalculator calculator = ctx.getPriorityCalculator();
        shown = calculator.getPrioritized(ctx.getReportService().getAllReports());
        tableModel.setRowCount(0);
        int rank = 1;
        for (ProblemReport r : shown) {
            String worker = r.getAssignment() == null ? "-" : r.getAssignment().getWorkerId();
            String urgency = r.isOpen() ? calculator.urgencyLabel(r.getPriorityScore()) : "-";
            tableModel.addRow(new Object[]{rank++, r.getReportId(), r.getLocation(), r.getType(),
                    UiUtil.severityName(r.getSeverity()), r.getAffectedHouseholds(), r.getDaysOpen(),
                    String.format("%.1f", r.getPriorityScore()), urgency, r.getStatus(), worker});
        }
        for (int i = 0; i < shown.size(); i++) {                // select the same report again
            if (shown.get(i).getReportId() == selectedId) {
                table.setRowSelectionInterval(i, i);
                break;
            }
        }
    }
}
