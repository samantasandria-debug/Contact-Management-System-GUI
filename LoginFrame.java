import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final AuthService auth = new AuthService();
    private final JTextField idField = new JTextField(18);
    private final JPasswordField passField = new JPasswordField(18);
    private int attempts = 0;

    public LoginFrame() {
        setTitle("Contact Management System - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel title = new JLabel("CONTACT MANAGEMENT SYSTEM", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setBorder(BorderFactory.createEmptyBorder(14, 10, 4, 10));

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        form.add(new JLabel("Email or phone:"));
        form.add(idField);
        form.add(new JLabel("Password:"));
        form.add(passField);

        JButton loginBtn = new JButton("1. Login");
        JButton registerBtn = new JButton("2. Registration");
        JButton forgotBtn = new JButton("3. Forgot Password");
        JButton exitBtn = new JButton("0. Exit System");

        JPanel buttons = new JPanel(new GridLayout(2, 2, 8, 8));
        buttons.setBorder(BorderFactory.createEmptyBorder(0, 20, 16, 20));
        buttons.add(loginBtn);
        buttons.add(registerBtn);
        buttons.add(forgotBtn);
        buttons.add(exitBtn);

        add(title, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        loginBtn.addActionListener(e -> doLogin());
        passField.addActionListener(e -> doLogin());
        registerBtn.addActionListener(e -> new RegisterDialog(this, auth).setVisible(true));
        forgotBtn.addActionListener(e -> new ForgotPasswordDialog(this, auth).setVisible(true));
        exitBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                    "All data is saved. Thank you for using Contact Management System.");
            System.exit(0);
        });

        pack();
        setLocationRelativeTo(null);
    }

    private void doLogin() {
        String id = idField.getText().trim();
        String password = new String(passField.getPassword());

        if (auth.findAccount(id) == null) {
            JOptionPane.showMessageDialog(this, "No account found. Please register first.");
            return;
        }
        User user = auth.loginWith(id, password);
        if (user != null) {
            JOptionPane.showMessageDialog(this, "Login successful!");
            dispose();
            new HomeFrame(user).setVisible(true);
            return;
        }
        attempts++;
        passField.setText("");
        if (attempts >= 3) {
            attempts = 0;
            JOptionPane.showMessageDialog(this,
                    "Too many wrong attempts. Try 'Forgot password'.");
        } else {
            JOptionPane.showMessageDialog(this,
                    "Wrong password. Attempts left: " + (3 - attempts));
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
