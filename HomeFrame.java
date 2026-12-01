import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class HomeFrame extends JFrame {
    private final User user;
    private final ArrayList<Contact> contacts;
    private final DefaultTableModel model;
    private final JTable table;
    private final JLabel totalLabel = new JLabel();
    private final JTextField searchField = new JTextField(14);
    private final JComboBox<String> categoryBox = new JComboBox<>();

    public HomeFrame(User user) {
        this.user = user;
        this.contacts = FileHandler.loadContacts(user.getPhone());

        setTitle("HOME PAGE - Contact Management System");
        setSize(860, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // ---- top: logged in info + search + category ----
        JLabel loggedIn = new JLabel("Logged in as: " + user.getName() + " (" + user.getPhone() + ")");
        loggedIn.setFont(new Font("SansSerif", Font.BOLD, 14));

        categoryBox.addItem("ALL");
        for (Category c : Category.values()) {
            categoryBox.addItem(c.name());
        }
        JButton searchBtn = new JButton("Search");
        JButton showAllBtn = new JButton("Show All");

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Name/phone/email/org/designation:"));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(new JLabel("  Category:"));
        searchPanel.add(categoryBox);
        searchPanel.add(showAllBtn);

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.setBorder(BorderFactory.createEmptyBorder(8, 10, 0, 10));
        top.add(loggedIn);
        top.add(searchPanel);

        // ---- center: table ----
        model = new DefaultTableModel(
                new String[]{"ID", "Name", "Phone", "Category", "Organization", "Designation"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(50);

        // ---- bottom: total + buttons ----
        JButton addBtn = new JButton("Add Contact");
        JButton detailsBtn = new JButton("View Details");
        JButton updateBtn = new JButton("Update Contact");
        JButton deleteBtn = new JButton("Delete Contact");
        JButton logoutBtn = new JButton("Logout");
        JButton exitBtn = new JButton("Exit System");

        JPanel buttons = new JPanel();
        buttons.add(addBtn);
        buttons.add(detailsBtn);
        buttons.add(updateBtn);
        buttons.add(deleteBtn);
        buttons.add(logoutBtn);
        buttons.add(exitBtn);

        JPanel bottom = new JPanel(new BorderLayout());
        totalLabel.setBorder(BorderFactory.createEmptyBorder(4, 10, 0, 10));
        bottom.add(totalLabel, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        // ---- actions ----
        addBtn.addActionListener(e -> {
            ContactDialog d = new ContactDialog(this, user, contacts, null);
            d.setVisible(true);
            if (d.isSaved()) {
                showList(contacts);
            }
        });

        updateBtn.addActionListener(e -> {
            Contact c = selectedContact();
            if (c == null) {
                return;
            }
            ContactDialog d = new ContactDialog(this, user, contacts, c);
            d.setVisible(true);
            if (d.isSaved()) {
                showList(contacts);
            }
        });

        deleteBtn.addActionListener(e -> {
            Contact c = selectedContact();
            if (c == null) {
                return;
            }
            int sure = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete " + c.getName() + "?",
                    "Delete Contact", JOptionPane.YES_NO_OPTION);
            if (sure == JOptionPane.YES_OPTION) {
                contacts.remove(c);
                FileHandler.saveContacts(user.getPhone(), contacts);
                showList(contacts);
                JOptionPane.showMessageDialog(this, "Contact deleted successfully!");
            }
        });

        detailsBtn.addActionListener(e -> {
            Contact c = selectedContact();
            if (c != null) {
                showDetails(c);
            }
        });

        searchBtn.addActionListener(e -> doSearch());
        searchField.addActionListener(e -> doSearch());

        categoryBox.addActionListener(e -> {
            String selected = (String) categoryBox.getSelectedItem();
            if (selected == null || selected.equals("ALL")) {
                showList(contacts);
            } else {
                showList(SearchContact.search(contacts, Category.valueOf(selected)));
            }
        });

        showAllBtn.addActionListener(e -> {
            searchField.setText("");
            categoryBox.setSelectedIndex(0);
            showList(contacts);
        });

        logoutBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                    "Logged out successfully. Goodbye, " + user.getName() + "!");
            dispose();
            new LoginFrame().setVisible(true);
        });

        exitBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                    "All data is saved. Thank you for using Contact Management System.");
            System.exit(0);
        });

        showList(contacts);
    }

    // list ke A-Z sort kore table e dekhay
    private void showList(ArrayList<Contact> list) {
        ArrayList<Contact> sorted = new ArrayList<>(list);
        sorted.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));

        model.setRowCount(0);
        for (Contact c : sorted) {
            model.addRow(new Object[]{c.getId(), c.getName(), c.getPhone(),
                    c.getCategory(), c.getOrganizationName(), c.getDesignation()});
        }
        totalLabel.setText("Total: " + sorted.size() + " contact(s)");
    }

    private void doSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter search text.");
            return;
        }
        ArrayList<Contact> result = SearchContact.search(contacts, keyword);
        if (result.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No matching contact found.");
            return;
        }
        showList(result);
    }

    private Contact selectedContact() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a contact from the table first.");
            return null;
        }
        int id = (Integer) model.getValueAt(row, 0);
        return SearchContact.findById(contacts, id);
    }

    private static String dash(String s) {
        return (s == null || s.isEmpty()) ? "-" : s;
    }

    private void showDetails(Contact c) {
        String text = "ID           : " + c.getId() + "\n"
                + "Name         : " + c.getName() + "\n"
                + "Phone        : " + c.getPhone() + "\n"
                + "Email        : " + dash(c.getEmail()) + "\n"
                + "Address      : " + dash(c.getAddress()) + "\n"
                + "Category     : " + c.getCategory() + "\n"
                + "Organization : " + dash(c.getOrganizationName()) + "\n"
                + "Designation  : " + dash(c.getDesignation());
        JOptionPane.showMessageDialog(this, text, "Contact Details",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
