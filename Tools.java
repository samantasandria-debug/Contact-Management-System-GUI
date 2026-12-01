import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;

// "Tools" menu: import/export, duplicate finder, upcoming birthdays, statistics.
public class Tools {

    public static void run(ArrayList<Contact> contacts, ArrayList<Contact> trash, User user) {
        while (true) {
            System.out.println("\n================ TOOLS ================");
            System.out.println("1. Export contacts to CSV");
            System.out.println("2. Import contacts from CSV");
            System.out.println("3. Find duplicate contacts");
            System.out.println("4. Upcoming birthdays (next 30 days)");
            System.out.println("5. Statistics");
            System.out.println("0. Back");
            int choice = Input.readInt("Choose: ");

            try {
                if (choice == 0) {
                    return;
                } else if (choice == 1) {
                    ImportExport.export(contacts, user);
                } else if (choice == 2) {
                    ImportExport.importFile(contacts, trash, user);
                } else if (choice == 3) {
                    findDuplicates(contacts);
                } else if (choice == 4) {
                    upcomingBirthdays(contacts, 30);
                } else if (choice == 5) {
                    statistics(contacts, trash);
                } else {
                    System.out.println("Invalid choice.");
                }
            } catch (BackException e) {
                System.out.println("Cancelled.");
            }
        }
    }

    // Two contacts are duplicates if they have the same name or the same (non-empty) email.
    private static void findDuplicates(ArrayList<Contact> allContacts) {
        ArrayList<Contact> contacts = ViewContacts.unlocked(allContacts);
        System.out.println("\n------- Duplicate check -------");
        int groups = 0;
        for (int i = 0; i < contacts.size(); i++) {
            for (int j = i + 1; j < contacts.size(); j++) {
                Contact a = contacts.get(i);
                Contact b = contacts.get(j);
                boolean sameName = a.getName().equalsIgnoreCase(b.getName());
                boolean sameEmail = !a.getEmail().isEmpty() && a.getEmail().equalsIgnoreCase(b.getEmail());
                if (sameName || sameEmail) {
                    groups++;
                    System.out.println("Possible duplicate (" + (sameName ? "same name" : "same email") + "):");
                    System.out.println("  ID " + a.getId() + ": " + a.getName() + " - " + a.getPhone());
                    System.out.println("  ID " + b.getId() + ": " + b.getName() + " - " + b.getPhone());
                }
            }
        }
        if (groups == 0) {
            System.out.println("No duplicates found. Your contacts are clean!");
        } else {
            System.out.println("\n" + groups + " possible duplicate pair(s). Use Update/Delete to fix them.");
        }
    }

    // Next time this birthday happens (this year, or next year if already passed).
    private static LocalDate nextBirthday(String birthday, LocalDate today) {
        LocalDate born = LocalDate.parse(birthday, Validator.DATE_FORMAT);
        int year = today.getYear();
        LocalDate next = safeDate(year, born.getMonthValue(), born.getDayOfMonth());
        if (next.isBefore(today)) {
            next = safeDate(year + 1, born.getMonthValue(), born.getDayOfMonth());
        }
        return next;
    }

    // 29 Feb in a non-leap year becomes 28 Feb.
    private static LocalDate safeDate(int year, int month, int day) {
        int max = LocalDate.of(year, month, 1).lengthOfMonth();
        return LocalDate.of(year, month, Math.min(day, max));
    }

    private static void upcomingBirthdays(ArrayList<Contact> allContacts, int days) {
        ArrayList<Contact> contacts = ViewContacts.unlocked(allContacts);
        System.out.println("\n------- Birthdays in the next " + days + " days -------");
        LocalDate today = LocalDate.now();
        int count = 0;
        for (Contact c : contacts) {
            if (c.getBirthday().isEmpty() || !Validator.isValidBirthday(c.getBirthday())) {
                continue;
            }
            LocalDate next = nextBirthday(c.getBirthday(), today);
            long left = ChronoUnit.DAYS.between(today, next);
            if (left <= days) {
                int age = next.getYear() - LocalDate.parse(c.getBirthday(), Validator.DATE_FORMAT).getYear();
                String when = left == 0 ? "TODAY!" : "in " + left + " day(s)";
                System.out.println(c.getName() + " - " + c.getBirthday().substring(0, 5)
                        + " - turns " + age + " " + when);
                count++;
            }
        }
        if (count == 0) {
            System.out.println("No birthdays coming up.");
        }
    }

    private static void statistics(ArrayList<Contact> allContacts, ArrayList<Contact> trash) {
        ArrayList<Contact> contacts = ViewContacts.unlocked(allContacts);
        System.out.println("\n------------- Statistics -------------");
        System.out.println("Total contacts   : " + contacts.size() + " (+ " + (allContacts.size() - contacts.size())
                + " locked)");
        System.out.println("Favorites        : " + ViewContacts.favorites(contacts).size());
        System.out.println("In trash         : " + trash.size());

        int withEmail = 0;
        int withBirthday = 0;
        for (Contact c : contacts) {
            if (!c.getEmail().isEmpty()) {
                withEmail++;
            }
            if (!c.getBirthday().isEmpty()) {
                withBirthday++;
            }
        }
        System.out.println("With email       : " + withEmail);
        System.out.println("With birthday    : " + withBirthday);

        System.out.println("\nContacts per category:");
        for (Category category : Category.values()) {
            int n = SearchContact.search(contacts, category).size();
            if (n > 0) {
                System.out.printf("  %-11s : %d%n", category, n);
            }
        }
    }
}
