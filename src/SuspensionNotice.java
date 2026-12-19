public class SuspensionNotice extends Notification {   // RefinedAbstraction
    private final String prescriptionId;
    private final String reason;

    public SuspensionNotice(String address, NotificationChannel channel,
                            String prescriptionId, String reason) {
        super(address, channel);
        this.prescriptionId = prescriptionId;
        this.reason = reason;
    }

    @Override
    protected String buildText() {
        return "Prescription " + prescriptionId + " is on hold/suspended. Reason: " + reason;
    }
}