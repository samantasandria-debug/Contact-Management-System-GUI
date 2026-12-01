import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

// Export / import contacts as a CSV file (opens in Excel and Google Sheets).
public class ImportExport {

    private static final String HEADER =
            "Name,Phone,Email,Address,Category,Organization,Designation,Favorite,Birthday,Notes";

    private static String csv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    public static void export(ArrayList<Contact> allContacts, User user) {
        // Locked contacts are never written to the export file.
        ArrayList<Contact> contacts = ViewContacts.unlocked(allContacts);
        if (contacts.size() < allContacts.size()) {
            System.out.println("Note: locked contacts are not exported.");
        }
        if (contacts.isEmpty()) {
            System.out.println("You have no contacts to export.");
            return;
        }
        String fileName = "contacts_export_" + user.getPhone() + ".csv";
        try (PrintWriter pw = new PrintWriter(new FileWriter(fileName))) {
            pw.println(HEADER);
            for (Contact c : contacts) {
                pw.println(csv(c.getName()) + "," + csv(c.getPhone()) + "," + csv(c.getEmail()) + ","
                        + csv(c.getAddress()) + "," + c.getCategory() + ","
                        + csv(c.getOrganizationName()) + "," + csv(c.getDesignation()) + ","
                        + c.isFavorite() + "," + csv(c.getBirthday()) + "," + csv(c.getNotes()));
            }
            System.out.println(contacts.size() + " contact(s) exported to: "
                    + new File(fileName).getAbsolutePath());
        } catch (IOException e) {
            System.out.println("Could not write file: " + e.getMessage());
        }
    }

    // Splits one CSV line into fields (handles "quoted, text" and "" inside quotes).
    static ArrayList<String> parseLine(String line) {
        ArrayList<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else if (ch == '"') {
                    inQuotes = false;
                } else {
                    current.append(ch);
                }
            } else if (ch == '"') {
                inQuotes = true;
            } else if (ch == ',') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        fields.add(current.toString());
        return fields;
    }

    private static String clean(ArrayList<String> f, int index) {
        if (index >= f.size()) {
            return "";
        }
        return f.get(index).trim().replace("|", " ");
    }

    public static void importFile(ArrayList<Contact> contacts, ArrayList<Contact> trash, User user) {
        System.out.println("The CSV file needs these columns in this order:");
        System.out.println(HEADER);
        System.out.println("(Tip: export first, then edit that file in Excel.)");
        String path = Input.readRequired("CSV file path: ");

        File file = new File(path);
        if (!file.exists() || !file.isFile()) {
            System.out.println("File not found: " + path);
            return;
        }

        int added = 0;
        int skipped = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNo = 0;
            while ((line = br.readLine()) != null) {
                lineNo++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                ArrayList<String> f = parseLine(line);
                if (lineNo == 1 && clean(f, 0).equalsIgnoreCase("Name")) {
                    continue; // header row
                }

                String name = clean(f, 0);
                String phone = clean(f, 1);
                String email = clean(f, 2);
                String birthday = clean(f, 8);

                String problem = null;
                if (name.isEmpty()) {
                    problem = "name is empty";
                } else if (!Validator.isValidPhone(phone)) {
                    problem = "invalid phone";
                } else if (AddContact.phoneExists(contacts, phone)) {
                    problem = "phone already exists";
                } else if (!email.isEmpty() && !Validator.isValidEmail(email)) {
                    problem = "invalid email";
                } else if (!birthday.isEmpty() && !Validator.isValidBirthday(birthday)) {
                    problem = "invalid birthday";
                }
                if (problem != null) {
                    System.out.println("Line " + lineNo + " skipped (" + problem + ")");
                    skipped++;
                    continue;
                }

                Category category = Category.OTHER;
                try {
                    category = Category.valueOf(clean(f, 4).toUpperCase());
                } catch (IllegalArgumentException e) {
                    // unknown category -> OTHER
                }

                contacts.add(new Contact(AddContact.nextId(contacts, trash), name, phone, email,
                        clean(f, 3), category, clean(f, 5), clean(f, 6),
                        clean(f, 7).equalsIgnoreCase("true"), birthday, clean(f, 9)));
                added++;
            }
        } catch (IOException e) {
            System.out.println("Could not read file: " + e.getMessage());
            return;
        }

        if (added > 0) {
            FileHandler.saveContacts(user.getPhone(), contacts);
        }
        System.out.println("Import finished: " + added + " added, " + skipped + " skipped.");
    }
}
