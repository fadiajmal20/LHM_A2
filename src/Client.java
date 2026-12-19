import java.util.ArrayList;
import java.util.List;

public class Client extends Person {
    private final String clientId;
    private final List<String> allergies = new ArrayList<>();

    public Client(String clientId, String name, String phone, String email, String allergy) {
        super(name, phone, email);
        this.clientId = clientId;
        this.allergies.add(allergy.toLowerCase());
    }

    public String getClientId() { return clientId; }

    public List<String> getAllergies() { return allergies; }

    @Override
    public String getRole() { return "Client"; }
}