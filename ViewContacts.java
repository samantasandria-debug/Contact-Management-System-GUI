import java.util.ArrayList;
import java.util.Comparator;

public class ViewContacts {

    public static void printTable(ArrayList<Contact> list) {
        if (list.isEmpty()) {
            System.out.println("No contacts found.");
            return;
        }
        System.out.println();
        System.out.printf("%-4s %-3s %-20s %-13s %-11s %-20s %-14s%n",
                "ID", "Fav", "Name", "Phone", "Category", "Organization", "Designation");
        System.out.println("----------------------------------------------------------------------------------------");
        for (Contact c : list) {
            System.out.printf("%-4d %-3s %-20.20s %-13s %-11s %-20.20s %-14.14s%n",
                    c.getId(), c.isFavorite() ? "*" : "", c.getName(), c.getPhone(), c.getCategory(),
                    c.getOrganizationName(), c.getDesignation());
        }
        System.out.println("----------------------------------------------------------------------------------------");
        System.out.println("Total: " + list.size() + " contact(s)");
    }

    // mode: 1 = A-Z, 2 = Z-A, 3 = newest first, 4 = oldest first
    public static ArrayList<Contact> sorted(ArrayList<Contact> contacts, int mode) {
        ArrayList<Contact> copy = new ArrayList<>(contacts);
        if (mode == 1) {
            copy.sort(Comparator.comparing(Contact::getName, String.CASE_INSENSITIVE_ORDER));
        } else if (mode == 2) {
            copy.sort(Comparator.comparing(Contact::getName, String.CASE_INSENSITIVE_ORDER).reversed());
        } else if (mode == 3) {
            copy.sort(Comparator.comparingInt(Contact::getId).reversed());
        } else {
            copy.sort(Comparator.comparingInt(Contact::getId));
        }
        return copy;
    }

    private static int readSortMode() {
        System.out.println("Sort by:");
        System.out.println("  1. Name A-Z");
        System.out.println("  2. Name Z-A");
        System.out.println("  3. Newest added first");
        System.out.println("  4. Oldest added first");
        while (true) {
            int mode = Input.readInt("Sort option: ");
            if (mode >= 1 && mode <= 4) {
                return mode;
            }
            System.out.println("Choose 1 to 4.");
        }
    }

    // Contacts that are NOT locked (these are the only ones shown in normal screens).
    public static ArrayList<Contact> unlocked(ArrayList<Contact> contacts) {
        ArrayList<Contact> result = new ArrayList<>();
        for (Contact c : contacts) {
            if (!c.isLocked()) {
                result.add(c);
            }
        }
        return result;
    }

    public static ArrayList<Contact> lockedOnly(ArrayList<Contact> contacts) {
        ArrayList<Contact> result = new ArrayList<>();
        for (Contact c : contacts) {
            if (c.isLocked()) {
                result.add(c);
            }
        }
        return result;
    }

    public static ArrayList<Contact> favorites(ArrayList<Contact> contacts) {
        ArrayList<Contact> result = new ArrayList<>();
        for (Contact c : contacts) {
            if (c.isFavorite()) {
                result.add(c);
            }
        }
        return result;
    }

    public static void run(ArrayList<Contact> allContacts) {
        while (true) {
            ArrayList<Contact> contacts = unlocked(allContacts);
            System.out.println("\n=========== VIEW CONTACTS ===========");
            if (contacts.isEmpty()) {
                System.out.println("You have no contacts yet. Add one first.");
                return;
            }
            System.out.println("1. View all contacts (with sorting)");
            System.out.println("2. View by category");
            System.out.println("3. View favorites");
            System.out.println("4. View full details of one contact");
            System.out.println("0. Back");
            int choice = Input.readInt("Choose: ");

            try {
                if (choice == 0) {
                    return;
                } else if (choice == 1) {
                    printTable(sorted(contacts, readSortMode()));
                } else if (choice == 2) {
                    Category category = Input.readCategory();
                    printTable(SearchContact.search(contacts, category));
                } else if (choice == 3) {
                    printTable(favorites(contacts));
                } else if (choice == 4) {
                    int id = Input.readInt("Enter contact ID: ");
                    Contact found = SearchContact.findById(contacts, id);
                    if (found == null) {
                        System.out.println("No contact found with ID " + id);
                    } else {
                        found.display();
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
