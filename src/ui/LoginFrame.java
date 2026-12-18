package ui;
import model.Resident;
import model.User;
import service.AppContext;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.GridLayout;
public class LoginFrame extends JFrame {
    private final AppContext ctx;
    private final JTextField idField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JLabel messageLabel = new JLabel(" ", SwingConstants.CENTER);
    public LoginFrame(AppContext ctx) {
        this.ctx = ctx;
        setTitle("Water Supply System - Login");
        setSize(400, 270);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        JLabel title = new JLabel("Smart Community Water Supply System", SwingConstants.CENTER);
        title.setBorder(BorderFactory.createEmptyBorder(12, 10, 0, 10));
        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 20, 5, 20));
        JButton loginButton = new JButton("Login");
        JButton registerButton = new JButton("Register as resident");
        form.add(new JLabel("User ID:"));
        form.add(idField);
        form.add(new JLabel("Password:"));
        form.add(passwordField);
        form.add(registerButton);
        form.add(loginButton);
        add(title, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(messageLabel, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(loginButton);       // Enter key = Login
        loginButton.addActionListener(e -> handleLogin());
        registerButton.addActionListener(e -> handleRegister());
    }
    private void handleLogin() {
        String id = idField.getText().trim();
        String password = new String(passwordField.getPassword());
        User user = ctx.getUserManager().login(id, password);
        if (user == null) {
            messageLabel.setText("Wrong ID or password");
            return;
        }
        messageLabel.setText(" ");
        passwordField.setText("");
        setVisible(false);
        new DashboardFrame(ctx, user, this).setVisible(true);
    }
    private void handleRegister() {
        JTextField name = new JTextField();
        JTextField phone = new JTextField();
        JTextField address = new JTextField();
        JPasswordField password = new JPasswordField();
        Object[] fields = {"Full name:", name, "Phone number:", phone,
                "Address / area:", address, "Password (at least 4 characters):", password};
        int answer = JOptionPane.showConfirmDialog(this, fields, "Register as a resident",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            Resident r = ctx.registerResident(name.getText(), phone.getText(),
                    new String(password.getPassword()), address.getText());
            ctx.save();
            idField.setText(r.getId());
            UiUtil.info(this, "Registered. Your user ID is " + r.getId()
                    + ".\nUse it with your password to log in.");
        } catch (IllegalArgumentException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }
}