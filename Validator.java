import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public class Validator {

    public static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    public static boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    public static boolean isValidPhone(String phone) {
        return phone.matches("^01[3-9][0-9]{8}$");
    }

    // Birthday format: dd-MM-yyyy (example 25-12-2000). Must be a real date in the past.
    public static boolean isValidBirthday(String text) {
        try {
            LocalDate date = LocalDate.parse(text, DATE_FORMAT);
            return !date.isAfter(LocalDate.now());
        } catch (DateTimeException e) {
            return false;
        }
    }

    public static boolean isValidPassword(String password) {
        if (password.length() < 8) {
            return false;
        }
        boolean upper = false;
        boolean lower = false;
        boolean number = false;
        boolean special = false;

        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isUpperCase(c)) {
                upper = true;
            } else if (Character.isLowerCase(c)) {
                lower = true;
            } else if (Character.isDigit(c)) {
                number = true;
            } else if (!Character.isWhitespace(c)) {
                special = true;
            }
        }
        return upper && lower && number && special;
    }

    public static boolean isValidPassword(String password, String confirmPassword) {
        return isValidPassword(password) && password.equals(confirmPassword);
    }
}
