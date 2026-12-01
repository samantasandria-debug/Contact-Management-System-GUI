import java.util.ArrayList;

public class Favorites {

    public static void run(ArrayList<Contact> allContacts, User user) {
        while (true) {
            ArrayList<Contact> contacts = ViewContacts.unlocked(allContacts);
            System.out.println("\n============== FAVORITES ==============");
            if (contacts.isEmpty()) {
                System.out.println("You have no contacts yet. Add one first.");
                return;
            }
            System.out.println("1. Show my favorites");
            System.out.println("2. Add / remove a favorite");
            System.out.println("0. Back");
            int choice = Input.readInt("Choose: ");

            try {
                if (choice == 0) {
                    return;
                } else if (choice == 1) {
                    ViewContacts.printTable(ViewContacts.favorites(contacts));
                } else if (choice == 2) {
                    ViewContacts.printTable(contacts);
                    int id = Input.readInt("\nEnter contact ID: ");
                    Contact c = SearchContact.findById(contacts, id);
                    if (c == null) {
                        System.out.println("No contact found with ID " + id);
                    } else {
                        c.setFavorite(!c.isFavorite());
                        FileHandler.saveContacts(user.getPhone(), allContacts);
                        System.out.println(c.getName() + (c.isFavorite()
                                ? " added to favorites." : " removed from favorites."));
                    }
                } else {
                    System.out.println("Invalid choice.");
                }
            } catch (BackException e) {
                System.out.println("Cancelled.");
            }
        }
    }
}
