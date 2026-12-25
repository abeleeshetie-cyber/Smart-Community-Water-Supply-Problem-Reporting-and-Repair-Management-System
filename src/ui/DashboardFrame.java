package ui;

import model.Administrator;
import model.RepairWorker;
import model.Resident;
import model.User;
import service.AppContext;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

// The window shown after login. What it shows depends on the role.
public class DashboardFrame extends JFrame {

    public DashboardFrame(AppContext ctx, User user, LoginFrame loginFrame) {
        setTitle("Water Supply System - " + user.getName() + " (" + user.getRole() + ")");
        setSize(960, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout());

        // top bar: who is logged in + Logout
        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        top.add(new JLabel("Logged in as " + user.getName() + " (" + user.getId() + ")"),
                BorderLayout.WEST);
        JButton changePassword = new JButton("Change password");
        JButton logout = new JButton("Logout");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        buttons.add(changePassword);
        buttons.add(logout);
        top.add(buttons, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        add(buildContent(ctx, user), BorderLayout.CENTER);

        changePassword.addActionListener(e -> {
            if (UiUtil.changePassword(this, user)) {
                ctx.save();
            }
        });
        logout.addActionListener(e -> closeAndShowLogin(ctx, loginFrame));
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                closeAndShowLogin(ctx, loginFrame);
            }
        });
    }
    private void closeAndShowLogin(AppContext ctx, LoginFrame loginFrame) {
        ctx.save();
        dispose();
        loginFrame.setVisible(true);
    }

    // polymorphism in the screen: each role gets its own panel
    private JComponent buildContent(AppContext ctx, User user) {
        if (user instanceof Resident) {
            return new ResidentPanel(ctx, (Resident) user);
        }
        if (user instanceof RepairWorker) {
            return new WorkerPanel(ctx, (RepairWorker) user);
        }
        if (user instanceof Administrator) {
            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Problems by priority", new AdminPanel(ctx, (Administrator) user));
            tabs.addTab("Workers and admins", new WorkersTab(ctx));
            tabs.addTab("Statistics", new StatisticsPanel(ctx));
            tabs.addChangeListener(e -> {
                if (tabs.getSelectedComponent() instanceof Refreshable) {
                    ((Refreshable) tabs.getSelectedComponent()).refresh();
                }
            });
            return tabs;
        }
        return new JLabel("Unknown role");
    }
}
