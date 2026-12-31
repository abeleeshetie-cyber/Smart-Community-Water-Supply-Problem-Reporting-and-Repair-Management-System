package ui;
import model.Resident;
import model.User;
import service.AppContext;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;

public class LoginFrame extends JFrame {
    private static final Color BLUE = new Color(14, 92, 150);
    private static final Color BACKGROUND = new Color(234, 242, 248);
    private static final Font TEXT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font BOLD = new Font("Segoe UI", Font.BOLD, 14);

    private final AppContext ctx;
    private final JTextField idField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JLabel messageLabel = new JLabel(" ", SwingConstants.CENTER);
    public LoginFrame(AppContext ctx) {
        this.ctx = ctx;

        setTitle("Water Supply System - Login");
        setSize(520, 600);
        setMinimumSize(new Dimension(520, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);

        // GridBagLayout keeps the card in the middle, even in a maximized window
        JPanel background = new JPanel(new GridBagLayout());
        background.setBackground(BACKGROUND);
        background.add(buildCard());
        add(background, BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setBackground(BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(22, 10, 22, 10));

        JLabel title = new JLabel("Smart Community Water Supply System", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Report and track water problems", SwingConstants.CENTER);
        subtitle.setFont(TEXT);
        subtitle.setForeground(Color.WHITE);

        header.add(title);
        header.add(subtitle);
        return header;
    }

    private JPanel buildCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 215, 228)),
                BorderFactory.createEmptyBorder(24, 32, 24, 32)));

        styleField(idField);
        styleField(passwordField);

        JCheckBox showPassword = new JCheckBox("Show password");
        showPassword.setFont(TEXT);
        showPassword.setBackground(Color.WHITE);
        char hidden = passwordField.getEchoChar();
        showPassword.addActionListener(e ->
                passwordField.setEchoChar(showPassword.isSelected() ? 0 : hidden));

        messageLabel.setFont(TEXT);
        messageLabel.setForeground(new Color(190, 30, 45));

        JButton loginButton = new JButton("Login");
        styleButton(loginButton, BLUE, Color.WHITE);
        JButton registerButton = new JButton("Register as resident");
        styleButton(registerButton, Color.WHITE, BLUE);

        addRow(card, label("User ID"), 0);
        addRow(card, idField, 4);
        addRow(card, label("Password"), 14);
        addRow(card, passwordField, 4);
        addRow(card, showPassword, 6);
        addRow(card, messageLabel, 8);
        addRow(card, loginButton, 8);
        addRow(card, new JLabel("New resident?", SwingConstants.CENTER), 18);
        addRow(card, registerButton, 6);

        getRootPane().setDefaultButton(loginButton);       // Enter key = Login
        loginButton.addActionListener(e -> handleLogin());
        registerButton.addActionListener(e -> handleRegister());
        return card;
    }

    private JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(BOLD);
        return label;
    }

    private void styleField(JTextField field) {
        field.setFont(TEXT);
        field.setPreferredSize(new Dimension(300, 36));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(160, 180, 195)),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
    }

    // BasicButtonUI is needed, otherwise the Windows look ignores the button color
    private void styleButton(JButton button, Color background, Color text) {
        button.setUI(new BasicButtonUI());
        button.setFont(BOLD);
        button.setBackground(background);
        button.setForeground(text);
        button.setBorder(BorderFactory.createLineBorder(BLUE));
        button.setPreferredSize(new Dimension(300, 40));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void addRow(JPanel card, JComponent part, int spaceAbove) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(spaceAbove, 0, 0, 0);
        card.add(part, c);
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