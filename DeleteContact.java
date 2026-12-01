import java.util.ArrayList;

public class DeleteContact {

    // Delete moves the contact to Trash (like Google Contacts). It can be restored later.
    public static void run(ArrayList<Contact> contacts, ArrayList<Contact> trash, User user) {
        System.out.println("\n=========== DELETE CONTACT ===========");
        ArrayList<Contact> shown = ViewContacts.unlocked(contacts);
        if (shown.isEmpty()) {
            System.out.println("You have no contacts yet. Nothing to delete.");
            return;
        }
        System.out.println(Input.BACK_HINT);
        System.out.println("(Locked contacts are hidden. Unlock them first from Locked Contacts.)");
        ViewContacts.printTable(shown);

        int id = Input.readInt("\nEnter ID of the contact to delete: ");
        Contact c = SearchContact.findById(shown, id);
        if (c == null) {
            System.out.println("No contact found with ID " + id);
            return;
        }

        c.display();
        if (Input.readYesNo("Move this contact to Trash?")) {
            contacts.remove(c);
            trash.add(c);
            FileHandler.saveContacts(user.getPhone(), contacts);
            FileHandler.saveTrash(user.getPhone(), trash);
            System.out.println("Contact moved to Trash. You can restore it from the Trash menu.");
        } else {
            System.out.println("Delete cancelled.");
        }
    }
}
