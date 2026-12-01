import java.util.Scanner;

public class Input {
    private static Scanner sc = new Scanner(System.in);

    public static final String BACK_HINT = "(Type 'back' at any prompt to go back)";

    // Reads one line. Typing "back" cancels the current screen.
    public static String readLine(String message) {
        System.out.print(message);
        if (!sc.hasNextLine()) {
            System.out.println("\nInput closed. Exiting...");
            System.exit(0);
        }
        String text = sc.nextLine().trim();
        if (text.equalsIgnoreCase("back")) {
            throw new BackException();
        }
        return text.replace("|", " ");
    }

    public static String readRequired(String message) {
        String text = readLine(message);
        while (text.isEmpty()) {
            System.out.println("This field cannot be empty.");
            text = readLine(message);
        }
        return text;
    }

    public static int readInt(String message) {
        while (true) {
            String text = readLine(message);
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    public static boolean readYesNo(String message) {
        while (true) {
            String text = readLine(message + " (y/n): ");
            if (text.equalsIgnoreCase("y") || text.equalsIgnoreCase("yes")) {
                return true;
            }
            if (text.equalsIgnoreCase("n") || text.equalsIgnoreCase("no")) {
                return false;
            }
            System.out.println("Please type y or n.");
        }
    }

    public static Category readCategory() {
        Category[] all = Category.values();
        System.out.println("Choose category:");
        for (int i = 0; i < all.length; i++) {
            System.out.println("  " + (i + 1) + ". " + all[i]);
        }
        while (true) {
            int choice = readInt("Category number: ");
            if (choice >= 1 && choice <= all.length) {
                return all[choice - 1];
            }
            System.out.println("Invalid category number.");
        }
    }
}
