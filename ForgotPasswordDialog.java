import javax.swing.*;
import java.awt.*;

public class ForgotPasswordDialog extends JDialog {
    private final AuthService auth;
    private final JTextField idF = new JTextField(18);
    private final JTextField otpF = new JTextField(18);
    private final JPasswordField newF = new JPasswordField(18);
    private final JPasswordField confF = new JPasswordField(18);
    private final JButton resetBtn = new JButton("Verify OTP & Change Password");
    private User user;
    private int otp;
    private int attempts;

    public ForgotPasswordDialog(JFrame owner, AuthService auth) {
        super(owner, "Forgot Password", true);
        this.auth = auth;

        JButton sendBtn = new JButton("Send OTP");
        JButton cancelBtn = new JButton("Cancel");

        JPanel form = new JPanel(new GridLayout(5, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(14, 20, 6, 20));
        form.add(new JLabel("Registered email or phone:"));
        form.add(idF);
        form.add(new JLabel());
        form.add(sendBtn);
        form.add(new JLabel("Enter OTP:"));
        form.add(otpF);
        form.add(new JLabel("New password:"));
        form.add(newF);
        form.add(new JLabel("Confirm password:"));
        form.add(confF);

        JPanel buttons = new JPanel();
        buttons.add(resetBtn);
        buttons.add(cancelBtn);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        setOtpFieldsEnabled(false);

        sendBtn.addActionListener(e -> sendOtp());
        resetBtn.addActionListener(e -> resetPassword());
        cancelBtn.addActionListener(e -> dispose());

        pack();
        setLocationRelativeTo(owner);
    }

    private void setOtpFieldsEnabled(boolean on) {
        otpF.setEnabled(on);
        newF.setEnabled(on);
        confF.setEnabled(on);
        resetBtn.setEnabled(on);
    }

    private void sendOtp() {
        user = auth.findAccount(idF.getText());
        if (user == null) {
            JOptionPane.showMessageDialog(this, "No account found with this email/phone.");
            return;
        }
        String phone = user.getPhone();
        String masked = phone.substring(0, 3) + "****" + phone.substring(7);
        otp = auth.generateOtp();
        attempts = 0;
        setOtpFieldsEnabled(true);
        JOptionPane.showMessageDialog(this,
                "An OTP has been sent to " + masked + "\n[Demo mode] Your OTP is: " + otp);
    }

    private void resetPassword() {
        if (!otpF.getText().trim().equals(String.valueOf(otp))) {
            attempts++;
            if (attempts >= 3) {
                JOptionPane.showMessageDialog(this, "OTP verification failed.");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Wrong OTP. Attempts left: " + (3 - attempts));
            }
            return;
        }
        String p = new String(newF.getPassword());
        String c = new String(confF.getPassword());
        if (!Validator.isValidPassword(p)) {
            JOptionPane.showMessageDialog(this,
                    "Weak password!\nMinimum 8 characters, 1 uppercase, 1 lowercase,\n1 number and 1 special character.");
            return;
        }
        if (!p.equals(c)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match. Try again.");
            return;
        }
        auth.resetPassword(user, p);
        JOptionPane.showMessageDialog(this, "Password changed successfully! Please login.");
        dispose();
    }
}
