public class LHMSystem {

    public boolean checkAllergies(Client client, Prescription rx) {
        for (PrescriptionItem item : rx.getItems()) {
            if (client.getAllergies().contains(item.getMedicineName().toLowerCase())) {
                return true;                     // conflict found
            }
        }
        return false;
    }
    public boolean prepare(Client client, Practitioner practitioner, Prescription rx) {
        if (client == null || practitioner == null || rx == null) {   // OCL pre
            throw new IllegalArgumentException("Pre-condition failed: client, practitioner, rx required");
        }
        if (checkAllergies(client, rx)) {
            rx.hold();
            new SuspensionNotice(practitioner.getEmail(), new EmailChannel(),
                    rx.getId(), "allergy conflict, please review").send();
            return false;
        }
        rx.markReady();
        new ReadyNotice(client.getEmail(), new EmailChannel(), rx.getId()).send();
        new ReadyNotice(practitioner.getPhone(), new SmsChannel(), rx.getId()).send();
        return true;
    }
    public void pay(Prescription rx) {
        rx.markPaid();
    }

    public boolean collect(Prescription rx) {
        if (!rx.canBeCollected()) {
            System.out.println("Collection refused for " + rx.getId()
                    + " (status " + rx.getStatus() + ", paid " + rx.isPaid() + ")");
            return false;
        }
        rx.markCollected();
        System.out.println("Collected: " + rx.describe());
        return true;
    }
    public void suspend(Prescription rx, Client client, String reason) {
        rx.suspend();
        new SuspensionNotice(client.getPhone(), new SmsChannel(), rx.getId(), reason).send();
    }
}