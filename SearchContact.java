import java.util.ArrayList;

public class SearchContact {

    public static ArrayList<Contact> search(ArrayList<Contact> contacts, String keyword) {
        ArrayList<Contact> result = new ArrayList<>();
        String key = keyword.toLowerCase();
        for (Contact c : contacts) {
            if (c.getName().toLowerCase().contains(key)
                    || c.getPhone().contains(key)
                    || c.getEmail().toLowerCase().contains(key)
                    || c.getAddress().toLowerCase().contains(key)
                    || c.getOrganizationName().toLowerCase().contains(key)
                    || c.getDesignation().toLowerCase().contains(key)
                    || c.getNotes().toLowerCase().contains(key)) {
                result.add(c);
            }
        }
        return result;
    }

    public static ArrayList<Contact> search(ArrayList<Contact> contacts, Category category) {
        ArrayList<Contact> result = new ArrayList<>();
        for (Contact c : contacts) {
            if (c.getCategory() == category) {
                result.add(c);
            }
        }
        return result;
    }

    public static Contact findById(ArrayList<Contact> contacts, int id) {
        for (Contact c : contacts) {
            if (c.getId() == id) {
                return c;
            }
        }
        return null;
    }

    public static void run(ArrayList<Contact> allContacts) {
        while (true) {
            ArrayList<Contact> contacts = ViewContacts.unlocked(allContacts);
            System.out.println("\n=========== SEARCH CONTACT ===========");
            if (contacts.isEmpty()) {
                System.out.println("You have no contacts yet. Add one first.");
                return;
            }
            System.out.println("1. Search by name / phone / email / address / organization / note");
            System.out.println("2. Search by category");
            System.out.println("0. Back");
            int choice = Input.readInt("Choose: ");

            try {
                ArrayList<Contact> result;
                if (choice == 0) {
                    return;
                } else if (choice == 1) {
                    String keyword = Input.readRequired("Enter search text: ");
                    result = search(contacts, keyword);
                } else if (choice == 2) {
                    result = search(contacts, Input.readCategory());
                } else {
                    System.out.println("Invalid choice.");
                    continue;
                }

                if (result.isEmpty()) {
                    System.out.println("No matching contact found.");
                } else {
                    System.out.println(result.size() + " contact(s) found:");
                    for (Contact c : result) {
                        c.display();
                    }
                }
            } catch (BackException e) {
                System.out.println("Cancelled.");
            }
        }
    }
}
