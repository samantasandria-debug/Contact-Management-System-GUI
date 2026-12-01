import java.util.ArrayList;

// Locked contacts are hidden from every normal screen.
// You must enter your login password to open this menu.
public class LockedContacts {

    public static void run(ArrayList<Contact> contacts, User user, AuthService auth) {
        System.out.println("\n========== LOCKED CONTACTS ==========");
        System.out.println(Input.BACK_HINT);
        if (!auth.verifyPassword(user)) {
            System.out.println("Access denied.");
            return;
        }
        System.out.println("Unlocked. Leaving this menu locks everything again.");

        while (true) {
            System.out.println("\n---------- LOCKED CONTACTS MENU ----------");
            System.out.println("1. View locked contacts");
            System.out.println("2. View full details of a locked contact");
            System.out.println("3. Lock a contact");
            System.out.println("4. Unlock a contact (make it normal again)");
            System.out.println("0. Back (lock again)");
            int choice = Input.readInt("Choose: ");

            try {
                if (choice == 0) {
                    return;
                } else if (choice == 1) {
                    ViewContacts.printTable(ViewContacts.lockedOnly(contacts));
                } else if (choice == 2) {
                    Contact c = pick(ViewContacts.lockedOnly(contacts), "Enter ID of the locked contact: ");
                    if (c != null) {
                        c.display();
                    }
                } else if (choice == 3) {
                    Contact c = pick(ViewContacts.unlocked(contacts), "Enter ID of the contact to lock: ");
                    if (c != null) {
                        c.setLocked(true);
                        FileHandler.saveContacts(user.getPhone(), contacts);
                        System.out.println(c.getName() + " is now locked.");
                    }
                } else if (choice == 4) {
                    Contact c = pick(ViewContacts.lockedOnly(contacts), "Enter ID of the contact to unlock: ");
                    if (c != null) {
                        c.setLocked(false);
                        FileHandler.saveContacts(user.getPhone(), contacts);
                        System.out.println(c.getName() + " is unlocked (now a normal contact).");
                    }
                } else {
                    System.out.println("Invalid choice.");
                }
            } catch (BackException e) {
                System.out.println("Cancelled.");
            }
        }
    }

    // Shows the list, asks for an ID, returns that contact (or null).
    private static Contact pick(ArrayList<Contact> list, String message) {
        if (list.isEmpty()) {
            System.out.println("No contacts here.");
            return null;
        }
        ViewContacts.printTable(list);
        int id = Input.readInt("\n" + message);
        Contact c = SearchContact.findById(list, id);
        if (c == null) {
            System.out.println("No contact found with ID " + id);
        }
        return c;
    }
}
