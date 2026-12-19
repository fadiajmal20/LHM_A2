public abstract class Person {
    private final String name;
    private final String phone;
    private final String email;

    protected Person(String name, String phone, String email) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    public String getName()  { return name; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }

    public abstract String getRole();            // each subclass answers differently

    public String getContactDetails() {
        return getRole() + ": " + name + ", " + phone + ", " + email;
    }
}