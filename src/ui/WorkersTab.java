package ui;

import model.Administrator;
import model.RepairWorker;
import model.User;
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

// Used by an administrator: see all repair workers and administrators, and add new ones.
public class WorkersTab extends JPanel implements Refreshable {
    private static final String ROLE_WORKER = "Repair worker";
    private static final String ROLE_ADMIN = "Administrator";

    private final AppContext ctx;
    private final DefaultTableModel tableModel = UiUtil.readOnlyModel(
            "ID", "Name", "Phone", "Role", "Trade", "Status");
    private final JTextField nameField = new JTextField(12);
    private final JTextField phoneField = new JTextField(10);
    private final JPasswordField passwordField = new JPasswordField(8);
    private final JComboBox<String> roleBox =
            new JComboBox<>(new String[]{ROLE_WORKER, ROLE_ADMIN});
    private final JComboBox<String> tradeBox = new JComboBox<>(WorkerAssigner.TRADES);

    public WorkersTab(AppContext ctx) {
        this.ctx = ctx;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        form.setBorder(BorderFactory.createTitledBorder("Add a repair worker or an administrator"));
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Phone:"));
        form.add(phoneField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);
        form.add(new JLabel("Role:"));
        form.add(roleBox);
        form.add(new JLabel("Trade:"));
        form.add(tradeBox);
        JButton addButton = new JButton("Add account");
        form.add(addButton);
        add(form, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout());
        center.setBorder(BorderFactory.createTitledBorder("Repair workers and administrators"));
        center.add(new JScrollPane(new JTable(tableModel)), BorderLayout.CENTER);
        JButton refreshButton = new JButton("Refresh");
        center.add(refreshButton, BorderLayout.SOUTH);
        add(center, BorderLayout.CENTER);

        // an administrator has no trade, so the trade box is only used for workers
        roleBox.addActionListener(e ->
                tradeBox.setEnabled(ROLE_WORKER.equals(roleBox.getSelectedItem())));
        addButton.addActionListener(e -> addAccount());
        refreshButton.addActionListener(e -> refresh());
        refresh();
    }

    private void addAccount() {
        String name = nameField.getText();
        String phone = phoneField.getText();
        String password = new String(passwordField.getPassword());
        try {
            String id;
            String what;
            if (ROLE_ADMIN.equals(roleBox.getSelectedItem())) {
                Administrator admin = ctx.getUserManager().registerAdministrator(name, phone, password);
                id = admin.getId();
                what = "Administrator";
            } else {
                RepairWorker worker = ctx.registerWorker(name, phone, password,
                        (String) tradeBox.getSelectedItem());
                id = worker.getId();
                what = "Repair worker";
            }
            ctx.save();
            nameField.setText("");
            phoneField.setText("");
            passwordField.setText("");
            refresh();
            UiUtil.info(this, what + " added. The user ID is " + id + ".");
        } catch (IllegalArgumentException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        tableModel.setRowCount(0);
        for (User u : ctx.getUserManager().getAllUsers()) {
            if (u instanceof RepairWorker) {
                RepairWorker w = (RepairWorker) u;
                tableModel.addRow(new Object[]{w.getId(), w.getName(), w.getPhoneNumber(),
                        ROLE_WORKER, w.getTrade(), w.isAvailable() ? "Available" : "Busy"});
            } else if (u instanceof Administrator) {
                tableModel.addRow(new Object[]{u.getId(), u.getName(), u.getPhoneNumber(),
                        ROLE_ADMIN, "-", "-"});
            }
        }
    }
}
