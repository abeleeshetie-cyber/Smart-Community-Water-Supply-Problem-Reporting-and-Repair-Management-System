package ui;
import model.ProblemReport;
import service.AppContext;
import service.StatisticsService;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;
public class StatisticsPanel extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final JLabel summary = new JLabel(" ");
    private final DefaultTableModel locationModel = UiUtil.readOnlyModel("Location", "Reports");
    private final DefaultTableModel statusModel = UiUtil.readOnlyModel("Status", "Reports");
    private final DefaultTableModel typeModel = UiUtil.readOnlyModel("Problem type", "Reports");
    public StatisticsPanel(AppContext ctx) {
        this.ctx = ctx;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton refreshButton = new JButton("Refresh");
        top.add(refreshButton);
        top.add(summary);
        add(top, BorderLayout.NORTH);
        JPanel tables = new JPanel(new GridLayout(1, 3, 10, 0));
        tables.add(titled("Most affected locations", locationModel));
        tables.add(titled("Reports by status", statusModel));
        tables.add(titled("Reports by problem type", typeModel));
        add(tables, BorderLayout.CENTER);
        refreshButton.addActionListener(e -> refresh());
        refresh();
    }
    private JPanel titled(String title, DefaultTableModel model) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        return panel;
    }
    @Override
    public void refresh() {
        StatisticsService stats = ctx.getStatisticsService();
        List<ProblemReport> reports = ctx.getReportService().getAllReports();
        summary.setText("Total: " + reports.size() + "     Pending: " + stats.pendingCount(reports)
                + "     Resolved: " + stats.resolvedCount(reports));
        locationModel.setRowCount(0);
        for (Map.Entry<String, Integer> e : stats.countByLocation(reports).entrySet()) {
            locationModel.addRow(new Object[]{e.getKey(), e.getValue()});
        }
        statusModel.setRowCount(0);
        for (Map.Entry<model.Status, Integer> e : stats.countByStatus(reports).entrySet()) {
            statusModel.addRow(new Object[]{e.getKey(), e.getValue()});
        }
        typeModel.setRowCount(0);
        for (Map.Entry<model.ProblemType, Integer> e : stats.countByType(reports).entrySet()) {
            typeModel.addRow(new Object[]{e.getKey(), e.getValue()});
        }
    }
}
        
