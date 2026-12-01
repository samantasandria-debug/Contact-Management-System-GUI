public class Contact extends Person {
    private int id;
    private String address;
    private Category category;
    private String organizationName;
    private String designation;
    private boolean favorite;
    private String birthday;   // dd-MM-yyyy or empty
    private String notes;
    private boolean locked;    // hidden behind the login password

    public Contact(String name, String phone) {
        this(0, name, phone, "", "", Category.OTHER, "", "");
    }

    public Contact(int id, String name, String phone, String email, String address,
                   Category category, String organizationName, String designation) {
        this(id, name, phone, email, address, category, organizationName, designation,
                false, "", "");
    }

    public Contact(int id, String name, String phone, String email, String address,
                   Category category, String organizationName, String designation,
                   boolean favorite, String birthday, String notes) {
        this(id, name, phone, email, address, category, organizationName, designation,
                favorite, birthday, notes, false);
    }

    public Contact(int id, String name, String phone, String email, String address,
                   Category category, String organizationName, String designation,
                   boolean favorite, String birthday, String notes, boolean locked) {
        super(name, phone, email);
        this.locked = locked;
        this.id = id;
        this.address = address;
        this.category = category;
        this.organizationName = organizationName;
        this.designation = designation;
        this.favorite = favorite;
        this.birthday = birthday;
        this.notes = notes;
    }

    public int getId() {
        return id;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    public String getBirthday() {
        return birthday;
    }

    public void setBirthday(String birthday) {
        this.birthday = birthday;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public String toFileString() {
        return id + "|" + name + "|" + phone + "|" + email + "|" + address + "|"
                + category + "|" + organizationName + "|" + designation + "|"
                + favorite + "|" + birthday + "|" + notes + "|" + locked;
    }

    // Accepts the newest 12-field format and also the older 11 and 8-field formats,
    // so contact files saved by older versions still load.
    public static Contact fromFileString(String line) throws InvalidInputException {
        String[] p = line.split("\\|", -1);
        if (p.length != 8 && p.length != 11 && p.length != 12) {
            throw new InvalidInputException("Broken contact line");
        }
        try {
            boolean fav = false;
            String birthday = "";
            String notes = "";
            boolean locked = false;
            if (p.length >= 11) {
                fav = Boolean.parseBoolean(p[8]);
                birthday = p[9];
                notes = p[10];
            }
            if (p.length == 12) {
                locked = Boolean.parseBoolean(p[11]);
            }
            return new Contact(Integer.parseInt(p[0]), p[1], p[2], p[3], p[4],
                    Category.valueOf(p[5]), p[6], p[7], fav, birthday, notes, locked);
        } catch (IllegalArgumentException e) {
            throw new InvalidInputException("Broken contact line");
        }
    }

    private String show(String value) {
        if (value == null || value.isEmpty()) {
            return "-";
        }
        return value;
    }

    @Override
    public void display() {
        System.out.println("----------------------------------------");
        System.out.println("ID           : " + id + (favorite ? "   * FAVORITE" : "") + (locked ? "   [LOCKED]" : ""));
        System.out.println("Name         : " + name);
        System.out.println("Phone        : " + phone);
        System.out.println("Email        : " + show(email));
        System.out.println("Address      : " + show(address));
        System.out.println("Category     : " + category);
        System.out.println("Organization : " + show(organizationName));
        System.out.println("Designation  : " + show(designation));
        System.out.println("Birthday     : " + show(birthday));
        System.out.println("Notes        : " + show(notes));
        System.out.println("----------------------------------------");
    }
}
