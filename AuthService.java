import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Random;

public class AuthService {
    private ArrayList<User> users;

    public AuthService() {
        users = FileHandler.loadUsers();
    }

    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return password;
        }
    }

    private User findUser(String idText) {
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(idText) || u.getPhone().equals(idText)) {
                return u;
            }
        }
        return null;
    }

    private void printPasswordRules() {
        System.out.println("Password must have: minimum 8 characters, 1 uppercase,");
        System.out.println("1 lowercase, 1 number and 1 special character (@, #, $ ...)");
    }

    private String readNewPassword() {
        while (true) {
            String password = Input.readLine("Password: ");
            if (!Validator.isValidPassword(password)) {
                System.out.println("Weak password!");
                printPasswordRules();
                continue;
            }
            String confirm = Input.readLine("Confirm password: ");
            if (!Validator.isValidPassword(password, confirm)) {
                System.out.println("Passwords do not match. Try again.");
                continue;
            }
            return password;
        }
    }

    public void register() {
        System.out.println("\n========== REGISTRATION ==========");
        System.out.println(Input.BACK_HINT);
        String name = Input.readRequired("Full name: ");

        String email;
        while (true) {
            email = Input.readLine("Email: ").toLowerCase();
            if (!Validator.isValidEmail(email)) {
                System.out.println("Invalid email. Example: name@gmail.com");
                continue;
            }
            if (findUser(email) != null) {
                System.out.println("This email is already registered. Please login.");
                return;
            }
            break;
        }

        String phone;
        while (true) {
            phone = Input.readLine("Phone (01XXXXXXXXX): ");
            if (!Validator.isValidPhone(phone)) {
                System.out.println("Invalid phone. Use 11 digit number like 01712345678");
                continue;
            }
            if (findUser(phone) != null) {
                System.out.println("This phone is already registered. Please login.");
                return;
            }
            break;
        }

        String password = readNewPassword();

        users.add(new User(name, phone, email, hashPassword(password)));
        FileHandler.saveUsers(users);
        System.out.println("Registration successful! You can login now.");
    }

    public User login() {
        System.out.println("\n============== LOGIN ==============");
        System.out.println(Input.BACK_HINT);
        String idText = Input.readLine("Email or phone: ");
        User user = findUser(idText);
        if (user == null) {
            System.out.println("No account found. Please register first.");
            return null;
        }
        for (int i = 1; i <= 3; i++) {
            String password = Input.readLine("Password: ");
            if (user.getPasswordHash().equals(hashPassword(password))) {
                System.out.println("Login successful!");
                return user;
            }
            System.out.println("Wrong password. Attempts left: " + (3 - i));
        }
        System.out.println("Too many wrong attempts. Try 'Forgot password'.");
        return null;
    }

    // Asks the logged-in user for the password (3 attempts). Used to open Locked Contacts.
    public boolean verifyPassword(User user) {
        for (int i = 1; i <= 3; i++) {
            String password = Input.readLine("Enter your password: ");
            if (user.getPasswordHash().equals(hashPassword(password))) {
                return true;
            }
            System.out.println("Wrong password. Attempts left: " + (3 - i));
        }
        return false;
    }

    // Logged-in user changes password: must know the current one first.
    public void changePassword(User user) {
        System.out.println("\n========== CHANGE PASSWORD ==========");
        System.out.println(Input.BACK_HINT);
        boolean ok = false;
        for (int i = 1; i <= 3; i++) {
            String current = Input.readLine("Current password: ");
            if (user.getPasswordHash().equals(hashPassword(current))) {
                ok = true;
                break;
            }
            System.out.println("Wrong password. Attempts left: " + (3 - i));
        }
        if (!ok) {
            System.out.println("Password not changed.");
            return;
        }
        String newPassword = readNewPassword();
        user.setPasswordHash(hashPassword(newPassword));
        FileHandler.saveUsers(users);
        System.out.println("Password changed successfully!");
    }

    public void forgotPassword() {
        System.out.println("\n========== FORGOT PASSWORD ==========");
        System.out.println(Input.BACK_HINT);
        String idText = Input.readLine("Enter your registered email or phone: ");
        User user = findUser(idText);
        if (user == null) {
            System.out.println("No account found with this email/phone.");
            return;
        }

        String phone = user.getPhone();
        String masked = phone.substring(0, 3) + "****" + phone.substring(7);
        int otp = 100000 + new Random().nextInt(900000);
        System.out.println("An OTP has been sent to " + masked);
        System.out.println("[Demo mode] Your OTP is: " + otp);

        boolean verified = false;
        for (int i = 1; i <= 3; i++) {
            String entered = Input.readLine("Enter OTP: ");
            if (entered.equals(String.valueOf(otp))) {
                verified = true;
                break;
            }
            System.out.println("Wrong OTP. Attempts left: " + (3 - i));
        }
        if (!verified) {
            System.out.println("OTP verification failed.");
            return;
        }

        System.out.println("OTP verified. Set a new password.");
        String newPassword = readNewPassword();
        user.setPasswordHash(hashPassword(newPassword));
        FileHandler.saveUsers(users);
        System.out.println("Password changed successfully! Please login.");
    }
         // ===== GUI er jonno notun method =====
    public User findAccount(String idText) {
        return findUser(idText.trim());
    }

    public User loginWith(String idText, String password) {
        User user = findUser(idText.trim());
        if (user != null && user.getPasswordHash().equals(hashPassword(password))) {
            return user;
        }
        return null;
    }

    // success hole null, error hole error message return kore
    public String registerWith(String name, String email, String phone,
                               String password, String confirm) {
        name = name.replace("|", " ").trim();
        email = email.trim().toLowerCase();
        phone = phone.trim();

        if (name.isEmpty()) {
            return "Name cannot be empty.";
        }
        if (!Validator.isValidEmail(email)) {
            return "Invalid email. Example: name@gmail.com";
        }
        if (!Validator.isValidPhone(phone)) {
            return "Invalid phone. Use 11 digit number like 01712345678";
        }
        if (findUser(email) != null) {
            return "This email is already registered. Please login.";
        }
        if (findUser(phone) != null) {
            return "This phone is already registered. Please login.";
        }
        if (!Validator.isValidPassword(password)) {
            return "Weak password! Minimum 8 characters, 1 uppercase,\n1 lowercase, 1 number and 1 special character.";
        }
        if (!password.equals(confirm)) {
            return "Passwords do not match.";
        }
        users.add(new User(name, phone, email, hashPassword(password)));
        FileHandler.saveUsers(users);
        return null;
    }

    public int generateOtp() {
        return 100000 + new Random().nextInt(900000);
    }

    public void resetPassword(User user, String newPassword) {
        user.setPasswordHash(hashPassword(newPassword));
        FileHandler.saveUsers(users);
    }















}
