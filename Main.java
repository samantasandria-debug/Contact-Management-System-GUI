import java.util.ArrayList;

public class Main {

    public static void main(String[] args) {
        AuthService auth = new AuthService();

        System.out.println("****************************************");
        System.out.println("*      CONTACT MANAGEMENT SYSTEM       *");
        System.out.println("****************************************");

        while (true) {
            System.out.println("\n----------- WELCOME -----------");
            System.out.println("1. Login");
            System.out.println("2. Registration");
            System.out.println("3. Forgot Password");
            System.out.println("0. Exit System");

            int choice;
            try {
                choice = Input.readInt("Choose: ");
            } catch (BackException e) {
                System.out.println("You are already on the first screen.");
                continue;
            }

            try {
                if (choice == 1) {
                    User user = auth.login();
                    if (user != null) {
                        homePage(user, auth);
                    }
                } else if (choice == 2) {
                    auth.register();
                } else if (choice == 3) {
                    auth.forgotPassword();
                } else if (choice == 0) {
                    exitSystem();
                } else {
                    System.out.println("Invalid choice. Try again.");
                }
            } catch (BackException e) {
                System.out.println("Cancelled. Back to welcome screen.");
            }
        }
    }

    private static void homePage(User user, AuthService auth) {
        ArrayList<Contact> contacts = FileHandler.loadContacts(user.getPhone());
        ArrayList<Contact> trash = FileHandler.loadTrash(user.getPhone());

        System.out.println("\nWelcome, " + user.getName() + "!");

        while (true) {
            System.out.println("\n============= HOME PAGE =============");
            System.out.println("Logged in as: " + user.getName() + " (" + user.getPhone() + ")");
            System.out.println("1. Add Contact");
            System.out.println("2. View Contacts");
            System.out.println("3. Search Contact");
            System.out.println("4. Update Contact");
            System.out.println("5. Delete Contact (move to Trash)");
            System.out.println("6. Favorites");
            System.out.println("7. Trash / Restore");
            System.out.println("8. Tools (Import, Export, Duplicates, Birthdays, Stats)");
            System.out.println("9. My Profile");
            System.out.println("10. Locked Contacts (password needed)");
            System.out.println("11. Logout");
            System.out.println("0. Exit System");
            System.out.println(Input.BACK_HINT);

            int choice;
            try {
                choice = Input.readInt("Choose: ");
            } catch (BackException e) {
                // "back" on the home page = go back to the welcome screen (logout)
                System.out.println("Logged out. Goodbye, " + user.getName() + "!");
                return;
            }

            try {
                if (choice == 1) {
                    AddContact.run(contacts, trash, user);
                } else if (choice == 2) {
                    ViewContacts.run(contacts);
                } else if (choice == 3) {
                    SearchContact.run(contacts);
                } else if (choice == 4) {
                    UpdateContact.run(contacts, user);
                } else if (choice == 5) {
                    DeleteContact.run(contacts, trash, user);
                } else if (choice == 6) {
                    Favorites.run(contacts, user);
                } else if (choice == 7) {
                    Trash.run(contacts, trash, user);
                } else if (choice == 8) {
                    Tools.run(contacts, trash, user);
                } else if (choice == 9) {
                    Profile.run(user, auth);
                } else if (choice == 10) {
                    LockedContacts.run(contacts, user, auth);
                } else if (choice == 11) {
                    System.out.println("Logged out successfully. Goodbye, " + user.getName() + "!");
                    return;
                } else if (choice == 0) {
                    exitSystem();
                } else {
                    System.out.println("Invalid choice. Try again.");
                }
            } catch (BackException e) {
                System.out.println("Cancelled. Back to home page.");
            }
        }
    }

    private static void exitSystem() {
        System.out.println("\nAll data is saved. Thank you for using Contact Management System.");
        System.exit(0);
    }
}
