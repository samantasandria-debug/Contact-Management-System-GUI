import java.util.ArrayList;

public class Trash {

    public static void run(ArrayList<Contact> contacts, ArrayList<Contact> trash, User user) {
        while (true) {
            System.out.println("\n================ TRASH ================");
            System.out.println("Deleted contacts stay here until you delete them permanently.");
            System.out.println("1. View trash");
            System.out.println("2. Restore a contact");
            System.out.println("3. Delete one contact permanently");
            System.out.println("4. Empty trash");
            System.out.println("0. Back");
            int choice = Input.readInt("Choose: ");

            try {
                if (choice == 0) {
                    return;
                } else if (choice == 1) {
                    ViewContacts.printTable(trash);
                } else if (choice == 2) {
                    restore(contacts, trash, user);
                } else if (choice == 3) {
                    deleteForever(trash, user);
                } else if (choice == 4) {
                    emptyTrash(trash, user);
                } else {
                    System.out.println("Invalid choice.");
                }
            } catch (BackException e) {
                System.out.println("Cancelled.");
            }
        }
    }

    private static void restore(ArrayList<Contact> contacts, ArrayList<Contact> trash, User user) {
        if (trash.isEmpty()) {
            System.out.println("Trash is empty.");
            return;
        }
        ViewContacts.printTable(trash);
        int id = Input.readInt("\nEnter ID of the contact to restore: ");
        Contact c = SearchContact.findById(trash, id);
        if (c == null) {
            System.out.println("No contact in trash with ID " + id);
            return;
        }
        if (AddContact.phoneExists(contacts, c.getPhone())) {
            System.out.println("Cannot restore: another contact already uses phone " + c.getPhone() + ".");
            System.out.println("Change or delete that contact first.");
            return;
        }
        trash.remove(c);
        contacts.add(c);
        FileHandler.saveContacts(user.getPhone(), contacts);
        FileHandler.saveTrash(user.getPhone(), trash);
        System.out.println("Contact restored: " + c.getName());
    }

    private static void deleteForever(ArrayList<Contact> trash, User user) {
        if (trash.isEmpty()) {
            System.out.println("Trash is empty.");
            return;
        }
        ViewContacts.printTable(trash);
        int id = Input.readInt("\nEnter ID of the contact to delete permanently: ");
        Contact c = SearchContact.findById(trash, id);
        if (c == null) {
            System.out.println("No contact in trash with ID " + id);
            return;
        }
        if (Input.readYesNo("Delete " + c.getName() + " forever? This cannot be undone")) {
            trash.remove(c);
            FileHandler.saveTrash(user.getPhone(), trash);
            System.out.println("Contact deleted permanently.");
        } else {
            System.out.println("Cancelled.");
        }
    }

    private static void emptyTrash(ArrayList<Contact> trash, User user) {
        if (trash.isEmpty()) {
            System.out.println("Trash is already empty.");
            return;
        }
        if (Input.readYesNo("Permanently delete all " + trash.size() + " contact(s) in trash?")) {
            trash.clear();
            FileHandler.saveTrash(user.getPhone(), trash);
            System.out.println("Trash emptied.");
        } else {
            System.out.println("Cancelled.");
        }
    }
}
