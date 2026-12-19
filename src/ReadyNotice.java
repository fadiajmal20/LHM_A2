public class ReadyNotice extends Notification {  // RefinedAbstraction
    private final String prescriptionId;

    public ReadyNotice(String address, NotificationChannel channel, String prescriptionId) {
        super(address, channel);
        this.prescriptionId = prescriptionId;
    }

    @Override
    protected String buildText() {
        return "Prescription " + prescriptionId + " is ready for collection.";
    }
}