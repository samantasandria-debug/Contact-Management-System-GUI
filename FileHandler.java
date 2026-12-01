import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

public class FileHandler {
    private static final String FOLDER = "data";
    private static final String USER_FILE = FOLDER + "/users.txt";

    private static void makeFolder() {
        File folder = new File(FOLDER);
        if (!folder.exists()) {
            folder.mkdirs();
        }
    }

    private static String contactFileName(String phone) {
        return FOLDER + "/contacts_" + phone + ".txt";
    }

    private static String trashFileName(String phone) {
        return FOLDER + "/trash_" + phone + ".txt";
    }

    public static ArrayList<User> loadUsers() {
        ArrayList<User> users = new ArrayList<>();
        File file = new File(USER_FILE);
        if (!file.exists()) {
            return users;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    users.add(User.fromFileString(line));
                } catch (InvalidInputException e) {
                    System.out.println("Skipped one broken line in users file.");
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read users file: " + e.getMessage());
        }
        return users;
    }

    public static void saveUsers(ArrayList<User> users) {
        makeFolder();
        try (PrintWriter pw = new PrintWriter(new FileWriter(USER_FILE))) {
            for (User u : users) {
                pw.println(u.toFileString());
            }
        } catch (IOException e) {
            System.out.println("Could not save users file: " + e.getMessage());
        }
    }

    private static ArrayList<Contact> readContactFile(String path) {
        ArrayList<Contact> contacts = new ArrayList<>();
        File file = new File(path);
        if (!file.exists()) {
            return contacts;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    contacts.add(Contact.fromFileString(line));
                } catch (InvalidInputException e) {
                    System.out.println("Skipped one broken line in " + file.getName());
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read " + file.getName() + ": " + e.getMessage());
        }
        return contacts;
    }

    private static void writeContactFile(String path, ArrayList<Contact> contacts) {
        makeFolder();
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            for (Contact c : contacts) {
                pw.println(c.toFileString());
            }
        } catch (IOException e) {
            System.out.println("Could not save " + path + ": " + e.getMessage());
        }
    }

    public static ArrayList<Contact> loadContacts(String phone) {
        return readContactFile(contactFileName(phone));
    }

    public static void saveContacts(String phone, ArrayList<Contact> contacts) {
        writeContactFile(contactFileName(phone), contacts);
    }

    // Trash (deleted contacts that can still be restored)
    public static ArrayList<Contact> loadTrash(String phone) {
        return readContactFile(trashFileName(phone));
    }

    public static void saveTrash(String phone, ArrayList<Contact> trash) {
        writeContactFile(trashFileName(phone), trash);
    }
}
