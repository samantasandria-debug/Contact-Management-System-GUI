import java.util.ArrayList;

public class AddContact {

    // Looks at contacts AND trash so an ID is never reused (restore stays safe).
    public static int nextId(ArrayList<Contact> contacts, ArrayList<Contact> trash) {
        int max = 0;
        for (Contact c : contacts) {
            if (c.getId() > max) {
                max = c.getId();
            }
        }
        for (Contact c : trash) {
            if (c.getId() > max) {
                max = c.getId();
            }
        }
        return max + 1;
    }

    public static boolean phoneExists(ArrayList<Contact> contacts, String phone) {
        for (Contact c : contacts) {
            if (c.getPhone().equals(phone)) {
                return true;
            }
        }
        return false;
    }

    public static boolean nameExists(ArrayList<Contact> contacts, String name) {
        for (Contact c : contacts) {
            if (c.getName().equalsIgnoreCase(name)) {
                return true;
            }
        }
        return false;
    }

    // Asks for a birthday until valid. Empty = skip.
    public static String readBirthday(String message) {
        while (true) {
            String text = Input.readLine(message);
            if (text.isEmpty() || Validator.isValidBirthday(text)) {
                return text;
            }
            System.out.println("Invalid date. Use dd-MM-yyyy, e.g. 25-12-2000 (must be a real past date).");
        }
    }

    public static void run(ArrayList<Contact> contacts, ArrayList<Contact> trash, User user) {
        System.out.println("\n============ ADD CONTACT ============");
        System.out.println(Input.BACK_HINT);
        String name = Input.readRequired("Name: ");

        if (nameExists(contacts, name)) {
            System.out.println("Warning: a contact named \"" + name + "\" already exists.");
            if (!Input.readYesNo("Add another one with the same name?")) {
                System.out.println("Cancelled.");
                return;
            }
        }

        String phone;
        while (true) {
            phone = Input.readLine("Phone (01XXXXXXXXX): ");
            if (!Validator.isValidPhone(phone)) {
                System.out.println("Invalid phone. Use 11 digit number like 01712345678");
            } else if (phoneExists(contacts, phone)) {
                System.out.println("A contact with this phone already exists.");
            } else {
                break;
            }
        }

        String email;
        while (true) {
            email = Input.readLine("Email (press Enter to skip): ");
            if (email.isEmpty() || Validator.isValidEmail(email)) {
                break;
            }
            System.out.println("Invalid email. Example: name@gmail.com");
        }

        String address = Input.readLine("Address (press Enter to skip): ");
        Category category = Input.readCategory();
        String organization = Input.readLine("Organization name, e.g. Dhaka University (Enter to skip): ");
        String designation = Input.readLine("Designation/Note, e.g. Teacher, Manager (Enter to skip): ");
        String birthday = readBirthday("Birthday dd-MM-yyyy (Enter to skip): ");
        String notes = Input.readLine("Notes (Enter to skip): ");
        boolean favorite = Input.readYesNo("Mark as favorite?");
        boolean locked = Input.readYesNo("Lock this contact (hidden, needs your password to view)?");

        Contact contact = new Contact(nextId(contacts, trash), name, phone, email, address,
                category, organization, designation, favorite, birthday, notes, locked);
        contacts.add(contact);
        FileHandler.saveContacts(user.getPhone(), contacts);

        System.out.println("\nContact added successfully!");
        contact.display();
    }
}
