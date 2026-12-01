public class Profile {

    public static void run(User user, AuthService auth) {
        while (true) {
            System.out.println("\n============== MY PROFILE ==============");
            user.display();
            System.out.println("\n1. Change password");
            System.out.println("0. Back");
            int choice = Input.readInt("Choose: ");

            try {
                if (choice == 0) {
                    return;
                } else if (choice == 1) {
                    auth.changePassword(user);
                } else {
                    System.out.println("Invalid choice.");
                }
            } catch (BackException e) {
                System.out.println("Cancelled.");
            }
        }
    }
}
