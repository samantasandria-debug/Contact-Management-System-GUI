import java.util.ArrayList;

public class UpdateContact {

    public static void run(ArrayList<Contact> contacts, User user) {
        System.out.println("\n=========== UPDATE CONTACT ===========");
        ArrayList<Contact> shown = ViewContacts.unlocked(contacts);
        if (shown.isEmpty()) {
            System.out.println("You have no contacts yet. Add one first.");
            return;
        }
        System.out.println(Input.BACK_HINT);
        System.out.println("(Locked contacts are hidden. Unlock them first from Locked Contacts.)");
        ViewContacts.printTable(shown);

        int id = Input.readInt("\nEnter ID of the contact to update: ");
        Contact c = SearchContact.findById(shown, id);
        if (c == null) {
            System.out.println("No contact found with ID " + id);
            return;
        }

        System.out.println("Press Enter to keep the old value. Type - (dash) to clear an optional field.");

        // Collect every new value first; nothing is changed until the very end,
        // so typing "back" half-way leaves the contact untouched.
        String name = Input.readLine("Name [" + c.getName() + "]: ");
        if (name.isEmpty()) {
            name = c.getName();
        }

        String phone = c.getPhone();
        while (true) {
            String text = Input.readLine("Phone [" + c.getPhone() + "]: ");
            if (text.isEmpty()) {
                break;
            }
            if (!Validator.isValidPhone(text)) {
                System.out.println("Invalid phone. Use 11 digit number like 01712345678");
            } else if (!text.equals(c.getPhone()) && AddContact.phoneExists(contacts, text)) {
                System.out.println("Another contact already has this phone.");
            } else {
                phone = text;
                break;
            }
        }

        String email = c.getEmail();
        while (true) {
            String text = Input.readLine("Email [" + c.getEmail() + "]: ");
            if (text.isEmpty()) {
                break;
            }
            if (text.equals("-")) {
                email = "";
                break;
            }
            if (Validator.isValidEmail(text)) {
                email = text;
                break;
            }
            System.out.println("Invalid email. Example: name@gmail.com");
        }

        String address = optional("Address", c.getAddress());

        Category category = c.getCategory();
        if (Input.readYesNo("Change category? Current is " + c.getCategory())) {
            category = Input.readCategory();
        }

        String org = optional("Organization", c.getOrganizationName());
        String designation = optional("Designation", c.getDesignation());

        String birthday = c.getBirthday();
        while (true) {
            String text = Input.readLine("Birthday dd-MM-yyyy [" + c.getBirthday() + "]: ");
            if (text.isEmpty()) {
                break;
            }
            if (text.equals("-")) {
                birthday = "";
                break;
            }
            if (Validator.isValidBirthday(text)) {
                birthday = text;
                break;
            }
            System.out.println("Invalid date. Use dd-MM-yyyy, e.g. 25-12-2000");
        }

        String notes = optional("Notes", c.getNotes());
        boolean favorite = Input.readYesNo("Favorite? Currently " + (c.isFavorite() ? "yes" : "no")
                + ". Make it favorite");

        c.setName(name);
        c.setPhone(phone);
        c.setEmail(email);
        c.setAddress(address);
        c.setCategory(category);
        c.setOrganizationName(org);
        c.setDesignation(designation);
        c.setBirthday(birthday);
        c.setNotes(notes);
        c.setFavorite(favorite);

        FileHandler.saveContacts(user.getPhone(), contacts);
        System.out.println("\nContact updated successfully!");
        c.display();
    }

    // Enter = keep old, "-" = clear, anything else = new value
    private static String optional(String label, String oldValue) {
        String text = Input.readLine(label + " [" + oldValue + "]: ");
        if (text.isEmpty()) {
            return oldValue;
        }
        if (text.equals("-")) {
            return "";
        }
        return text;
    }
}
