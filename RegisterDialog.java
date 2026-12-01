import javax.swing.*;
import java.awt.*;

public class RegisterDialog extends JDialog {

    public RegisterDialog(JFrame owner, AuthService auth) {
        super(owner, "Registration", true);

        JTextField nameF = new JTextField(18);
        JTextField emailF = new JTextField(18);
        JTextField phoneF = new JTextField(18);
        JPasswordField passF = new JPasswordField(18);
        JPasswordField confF = new JPasswordField(18);

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(14, 20, 6, 20));
        form.add(new JLabel("Full name:"));
        form.add(nameF);
        form.add(new JLabel("Email:"));
        form.add(emailF);
        form.add(new JLabel("Phone (01XXXXXXXXX):"));
        form.add(phoneF);
        form.add(new JLabel("Password:"));
        form.add(passF);
        form.add(new JLabel("Confirm password:"));
        form.add(confF);

        JLabel rules = new JLabel("<html>Password must have: minimum 8 characters, 1 uppercase,<br>"
                + "1 lowercase, 1 number and 1 special character (@, #, $ ...)</html>");
        rules.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        JButton registerBtn = new JButton("Register");
        JButton cancelBtn = new JButton("Cancel");
        JPanel buttons = new JPanel();
        buttons.add(registerBtn);
        buttons.add(cancelBtn);

        add(form, BorderLayout.NORTH);
        add(rules, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        registerBtn.addActionListener(e -> {
            String error = auth.registerWith(
                    nameF.getText(), emailF.getText(), phoneF.getText(),
                    new String(passF.getPassword()), new String(confF.getPassword()));
            if (error != null) {
                JOptionPane.showMessageDialog(this, error, "Error", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Registration successful! You can login now.");
                dispose();
            }
        });
        cancelBtn.addActionListener(e -> dispose());

        pack();
        setLocationRelativeTo(owner);
    }
}
