package ui;
import model.RepairWorker;
import service.AppContext;
import service.WorkerAssigner;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
// Used by the administrator: see all repair workers and add a new one.
public class WorkersTab extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final DefaultTableModel tableModel = UiUtil.readOnlyModel(
            "ID", "Name", "Phone", "Trade", "Status");
    private final JTextField nameField = new JTextField(12);
    private final JTextField phoneField = new JTextField(10);
    private final JPasswordField passwordField = new JPasswordField(8);
    private final JComboBox<String> tradeBox = new JComboBox<>(WorkerAssigner.TRADES);
    public WorkersTab(AppContext ctx) {
        this.ctx = ctx;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        form.setBorder(BorderFactory.createTitledBorder("Add a repair worker"));
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Phone:"));
        form.add(phoneField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);
        form.add(new JLabel("Trade:"));
        form.add(tradeBox);
        JButton addButton = new JButton("Add worker");
        form.add(addButton);
        add(form, BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(BorderFactory.createTitledBorder("Repair workers"));
        center.add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);
        JButton refreshButton = new JButton("Refresh");
        center.add(refreshButton, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);
        addButton.addActionListener(e -> addWorker());
        refreshButton.addActionListener(e -> refresh());
        refresh();
    }
    private void addWorker() {
        try {
            RepairWorker w = ctx.registerWorker(nameField.getText(), phoneField.getText(),
                    new String(passwordField.getPassword()), (String) tradeBox.getSelectedItem());
            ctx.save();
            nameField.setText("");
            phoneField.setText("");
            passwordField.setText("");
            refresh();
            UiUtil.info(this, "Worker added. The user ID is " + w.getId() + ".");
        } catch (IllegalArgumentException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }
    @Override
    public void refresh() {
        tableModel.setRowCount(0);
        for (RepairWorker w : ctx.getWorkerAssigner().getWorkers()) {
            tableModel.addRow(new Object[]{w.getId(), w.getName(), w.getPhoneNumber(), w.getTrade(),
                    w.isAvailable() ? "Available" : "Busy"});
        }
    }
}
