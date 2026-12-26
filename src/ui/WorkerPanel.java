package ui;
import model.ProblemReport;
import model.RepairWorker;
import service.AppContext;
import service.WorkerAssigner;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
public class WorkerPanel extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final RepairWorker worker;
    private final JLabel infoLabel = new JLabel(" ");
    private final DefaultTableModel tableModel = UiUtil.readOnlyModel(
            "ID", "Location", "Type", "Severity", "Status", "Assigned at");
    private final JTable table = new JTable(tableModel);
    private final JTextArea detailsArea = new JTextArea(7, 40);
    private List<ProblemReport> jobs = new ArrayList<>();
    public WorkerPanel(AppContext ctx, RepairWorker worker) {
        this.ctx = ctx;
        this.worker = worker;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel top = new JPanel(new BorderLayout());
        top.add(infoLabel, BorderLayout.NORTH);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton refreshButton = new JButton("Refresh");
        JButton startButton = new JButton("Start repair");
        JButton noteButton = new JButton("Add maintenance note");
        JButton resolveButton = new JButton("Mark as resolved");
        buttons.add(refreshButton);
        buttons.add(startButton);
        buttons.add(noteButton);
        buttons.add(resolveButton);
        top.add(buttons, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(BorderFactory.createTitledBorder("My jobs"));
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
        detailsArea.setEditable(false);
        JPanel south = new JPanel(new BorderLayout());
        south.setBorder(BorderFactory.createTitledBorder("Job details (select a job)"));
        south.add(new JScrollPane(detailsArea), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        refreshButton.addActionListener(e -> refresh());
        startButton.addActionListener(e -> startRepair());
        noteButton.addActionListener(e -> addNote());
        resolveButton.addActionListener(e -> resolve());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showDetails();
            }
        });
        refresh();
    }
    private ProblemReport selectedJob() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= jobs.size()) {
            UiUtil.info(this, "Please select a job in the table first.");
            return null;
        }
        return jobs.get(row);
    }

    private void startRepair() {
        ProblemReport job = selectedJob();
        if (job == null) {
            return;
        }
        try {
            ctx.getWorkerAssigner().startRepair(job);
            ctx.save();
            refresh();
        } catch (IllegalStateException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }
    private void addNote() {
        ProblemReport job = selectedJob();
        if (job == null) {
            return;
        }
        String note = JOptionPane.showInputDialog(this, "Maintenance note:");
        if (note == null) {
            return;
        }
        try {
            ctx.getWorkerAssigner().addNote(job, note);
            ctx.save();
            refresh();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }
    private void resolve() {
        ProblemReport job = selectedJob();
        if (job == null) {
            return;
        }
        try {
            WorkerAssigner assigner = ctx.getWorkerAssigner();
            assigner.completeRepair(job, worker);
            ctx.save();
            refresh();
        } catch (IllegalStateException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }
    private void showDetails() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= jobs.size()) {
            detailsArea.setText("");
            return;
        }
        detailsArea.setText(UiUtil.describeForStaff(jobs.get(row), ctx));
        detailsArea.setCaretPosition(0);
    }
    @Override
    public void refresh() {
        int selectedId = -1;
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0 && selectedRow < jobs.size()) {
            selectedId = jobs.get(selectedRow).getReportId();   // remember the selected job
        }
        infoLabel.setText(worker.getName() + " - trade: " + worker.getTrade()
                + " - " + (worker.isAvailable() ? "Available" : "Busy with a job"));
        jobs = ctx.getWorkerAssigner().getJobsFor(worker.getId(),
                ctx.getReportService().getAllReports());
        tableModel.setRowCount(0);
        for (ProblemReport r : jobs) {
            tableModel.addRow(new Object[]{r.getReportId(), r.getLocation(), r.getType(),
                    UiUtil.severityName(r.getSeverity()), r.getStatus(),
                    UiUtil.format(r.getAssignment().getAssignedAt())});;
        }
        detailsArea.setText("");
        for (int i = 0; i < jobs.size(); i++) {                  // select the same job again
            if (jobs.get(i).getReportId() == selectedId) {
                table.setRowSelectionInterval(i, i);
                break;
            }
        }
    }
}      
