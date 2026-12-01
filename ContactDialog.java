import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class ContactDialog extends JDialog {
    private final User user;
    private final ArrayList<Contact> contacts;
    private final Contact existing;   // null hole Add, na hole Update
    private boolean saved = false;

    private final JTextField nameF = new JTextField(20);
    private final JTextField phoneF = new JTextField(20);
    private final JTextField emailF = new JTextField(20);
    private final JTextField addressF = new JTextField(20);
    private final JTextField orgF = new JTextField(20);
    private final JTextField desigF = new JTextField(20);
    private final JComboBox<Category> categoryBox = new JComboBox<>(Category.values());

    public ContactDialog(JFrame owner, User user, ArrayList<Contact> contacts, Contact existing) {
        super(owner, existing == null ? "Add Contact" : "Update Contact", true);
        this.user = user;
        this.contacts = contacts;
        this.existing = existing;

        if (existing != null) {
            nameF.setText(existing.getName());
            phoneF.setText(existing.getPhone());
            emailF.setText(existing.getEmail());
            addressF.setText(existing.getAddress());
            categoryBox.setSelectedItem(existing.getCategory());
            orgF.setText(existing.getOrganizationName());
            desigF.setText(existing.getDesignation());
        }

        JPanel form = new JPanel(new GridLayout(7, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(14, 20, 8, 20));
        form.add(new JLabel("Name:"));
        form.add(nameF);
        form.add(new JLabel("Phone (01XXXXXXXXX):"));
        form.add(phoneF);
        form.add(new JLabel("Email:"));
        form.add(emailF);
        form.add(new JLabel("Address:"));
        form.add(addressF);
        form.add(new JLabel("Category:"));
        form.add(categoryBox);
        form.add(new JLabel("Organization:"));
        form.add(orgF);
        form.add(new JLabel("Designation:"));
        form.add(desigF);

        JButton saveBtn = new JButton(existing == null ? "Add" : "Update");
        JButton cancelBtn = new JButton("Cancel");
        JPanel buttons = new JPanel();
        buttons.add(saveBtn);
        buttons.add(cancelBtn);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        saveBtn.addActionListener(e -> save());
        cancelBtn.addActionListener(e -> dispose());

        pack();
        setLocationRelativeTo(owner);
    }

    public boolean isSaved() {
        return saved;
    }

    private static String clean(String s) {
        return s.replace("|", " ").trim();
    }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private int nextId() {
        int max = 0;
        for (Contact c : contacts) {
            if (c.getId() > max) {
                max = c.getId();
            }
        }
        return max + 1;
    }

    private void save() {
        String name = clean(nameF.getText());
        String phone = clean(phoneF.getText());
        String email = clean(emailF.getText());
        String address = clean(addressF.getText());
        String org = clean(orgF.getText());
        String desig = clean(desigF.getText());
        Category category = (Category) categoryBox.getSelectedItem();

        if (name.isEmpty()) {
            error("Name cannot be empty.");
            return;
        }
        if (!Validator.isValidPhone(phone)) {
            error("Invalid phone. Use 11 digit number like 01712345678");
            return;
        }
        boolean phoneChanged = (existing == null) || !phone.equals(existing.getPhone());
        if (phoneChanged && AddContact.phoneExists(contacts, phone)) {
            error("Another contact already has this phone.");
            return;
        }
        if (!email.isEmpty() && !Validator.isValidEmail(email)) {
            error("Invalid email. Example: name@gmail.com");
            return;
        }

        if (existing == null) {
            contacts.add(new Contact(nextId(), name, phone, email, address,
                    category, org, desig));
        } else {
            existing.setName(name);
            existing.setPhone(phone);
            existing.setEmail(email);
            existing.setAddress(address);
            existing.setCategory(category);
            existing.setOrganizationName(org);
            existing.setDesignation(desig);
        }
        FileHandler.saveContacts(user.getPhone(), contacts);
        saved = true;
        JOptionPane.showMessageDialog(this,
                existing == null ? "Contact added successfully!" : "Contact updated successfully!");
        dispose();
    }
}
