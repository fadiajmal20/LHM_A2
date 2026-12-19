import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        LHMSystem system = new LHMSystem();
        Client client = new Client("C001", "Layla Hassan", "0501234567", "layla@mail.com", "Penicillin");
        Practitioner doctor = new Practitioner("P001", "Dr Omar", "0507654321", "omar@lhm.com", "GP");
        System.out.println(client.getContactDetails());
        System.out.println(doctor.getContactDetails());

        System.out.println("\n--- Scenario 1: normal flow ---");
        RepeatPrescription rx1 = new RepeatPrescription("RX1", 3);
        rx1.addItem(new PrescriptionItem("Paracetamol", 2, 4.50));
        rx1.addItem(new PrescriptionItem("Ibuprofen", 1, 6.00));
        System.out.println("Cost: " + rx1.calculateCost());
        system.prepare(client, doctor, rx1);
        system.collect(rx1);                    // refused: not paid
        system.pay(rx1);
        system.collect(rx1);                    // allowed

        System.out.println("\n--- Scenario 2: allergy conflict ---");
        RepeatPrescription rx2 = new RepeatPrescription("RX2", 2);
        rx2.addItem(new PrescriptionItem("Penicillin", 1, 8.00));
        system.prepare(client, doctor, rx2);
        System.out.println("Status: " + rx2.getStatus());

        System.out.println("\n--- Scenario 3: suspend ---");
        RepeatPrescription rx3 = new RepeatPrescription("RX3", 1);
        rx3.addItem(new PrescriptionItem("Aspirin", 1, 3.00));
        system.prepare(client, doctor, rx3);
        system.suspend(rx3, client, "practitioner request");

        System.out.println("\n--- Polymorphism ---");
        OneOffPrescription rx4 = new OneOffPrescription("RX4", LocalDate.now().plusDays(7));
        rx4.addItem(new PrescriptionItem("Vitamin D", 1, 5.00));
        system.prepare(client, doctor, rx4);
        system.pay(rx4);
        List<Prescription> all = new ArrayList<>();
        all.add(rx1); all.add(rx2); all.add(rx3); all.add(rx4);
        for (Prescription p : all) {            // same call, different behaviour
            System.out.println(p.describe() + " -> collectable: " + p.canBeCollected());
        }

        System.out.println("\n--- Bridge proof: 2 notices x 2 channels, only 4 classes ---");
        NotificationChannel email = new EmailChannel();
        NotificationChannel sms = new SmsChannel();
        new ReadyNotice("layla@mail.com", email, "RX1").send();
        new ReadyNotice("0501234567", sms, "RX1").send();
        new SuspensionNotice("layla@mail.com", email, "RX3", "practitioner request").send();
        new SuspensionNotice("0501234567", sms, "RX3", "practitioner request").send();
    }
}