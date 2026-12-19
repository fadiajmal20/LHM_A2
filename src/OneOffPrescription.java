import java.time.LocalDate;

public class OneOffPrescription extends Prescription {
    private final LocalDate validUntil;

    public OneOffPrescription(String id, LocalDate validUntil) {
        super(id);
        this.validUntil = validUntil;
    }

    @Override
    public boolean canBeCollected() {
        return getStatus() == Status.READY && isPaid() && !LocalDate.now().isAfter(validUntil);
    }

    @Override
    public String describe() {
        return "One-off prescription " + getId() + " (valid until " + validUntil + ", "
                + getStatus() + ")";
    }
}