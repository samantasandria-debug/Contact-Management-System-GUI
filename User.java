public class User extends Person {
    private String passwordHash;

    public User(String name, String phone, String email, String passwordHash) {
        super(name, phone, email);
        this.passwordHash = passwordHash;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String toFileString() {
        return name + "|" + phone + "|" + email + "|" + passwordHash;
    }

    public static User fromFileString(String line) throws InvalidInputException {
        String[] p = line.split("\\|", -1);
        if (p.length != 4) {
            throw new InvalidInputException("Broken user line");
        }
        return new User(p[0], p[1], p[2], p[3]);
    }

    @Override
    public void display() {
        System.out.println("Name  : " + name);
        System.out.println("Phone : " + phone);
        System.out.println("Email : " + email);
    }
}
