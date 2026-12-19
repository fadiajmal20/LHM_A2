public class Practitioner extends Person {
    private final String staffId;
    private final String specialty;

    public Practitioner(String staffId, String name, String phone, String email, String specialty) {
        super(name, phone, email);
        this.staffId = staffId;
        this.specialty = specialty;
    }

    public String getStaffId()   { return staffId; }
    public String getSpecialty() { return specialty; }

    @Override
    public String getRole() { return "Practitioner"; }
}