import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;

public class LHMSystemTest {
    private LHMSystem system;
    private Client client;
    private Practitioner doctor;
    private RepeatPrescription rx;

    @Before
    public void setUp() {                         // seed data, fresh for every test
        system = new LHMSystem();
        client = new Client("C001", "Layla Hassan", "0501234567", "layla@mail.com", "Penicillin");
        doctor = new Practitioner("P001", "Dr Omar", "0507654321", "omar@lhm.com", "GP");
        rx = new RepeatPrescription("RX1", 3);
        rx.addItem(new PrescriptionItem("Paracetamol", 2, 4.50));
        rx.addItem(new PrescriptionItem("Ibuprofen", 1, 6.00));
    }

    // ---------- Normal flow ----------
    @Test
    public void testCostIsSumOfItems() {
        assertEquals(15.0, rx.calculateCost(), 0.001);              // R11
    }

    @Test
    public void testSafePrescriptionBecomesReady() {
        assertTrue(system.prepare(client, doctor, rx));
        assertEquals(Prescription.Status.READY, rx.getStatus());    // R12 else-branch
    }

    @Test
    public void testCollectAfterPaymentReducesRepeats() {
        system.prepare(client, doctor, rx);
        system.pay(rx);
        assertTrue(system.collect(rx));
        assertEquals(2, rx.getRepeatsRemaining());                  // R10
        assertEquals(Prescription.Status.COLLECTED, rx.getStatus());
    }

    // ---------- Alternative flows ----------
    @Test
    public void testAllergyConflictPutsOnHold() {
        RepeatPrescription bad = new RepeatPrescription("RX2", 2);
        bad.addItem(new PrescriptionItem("Penicillin", 1, 8.00));
        assertFalse(system.prepare(client, doctor, bad));
        assertEquals(Prescription.Status.ON_HOLD, bad.getStatus()); // R12 then-branch
    }

    @Test
    public void testCollectRefusedWhenNotPaid() {
        system.prepare(client, doctor, rx);
        assertFalse(system.collect(rx));
        assertEquals(3, rx.getRepeatsRemaining());                  // unchanged
    }

    @Test
    public void testSuspendReadyPrescription() {
        system.prepare(client, doctor, rx);
        system.suspend(rx, client, "practitioner request");
        assertEquals(Prescription.Status.SUSPENDED, rx.getStatus());
    }

    // ---------- OCL constraints (exceptions expected) ----------
    @Test(expected = IllegalArgumentException.class)
    public void testNegativeRepeatsRejected() {                     // R1
        new RepeatPrescription("X", -1);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testZeroQuantityRejected() {                        // R2
        new PrescriptionItem("Aspirin", 0, 3.0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeCostRejected() {                        // R3
        new PrescriptionItem("Aspirin", 1, -3.0);
    }

    @Test(expected = IllegalStateException.class)
    public void testReadyNeedsItems() {                             // R4
        new RepeatPrescription("Y", 1).markReady();
    }

    @Test(expected = IllegalStateException.class)
    public void testMarkCollectedNeedsPayment() {                   // R5
        rx.markReady();
        rx.markCollected();
    }

    @Test(expected = IllegalStateException.class)
    public void testCancelledCannotBeSuspended() {                  // R8
        rx.cancel();
        rx.suspend();
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNullClientRejected() {                          // R9
        system.prepare(null, doctor, rx);
    }

    // ---------- Polymorphism and Bridge ----------
    @Test
    public void testOneOffPolymorphism() {
        OneOffPrescription one = new OneOffPrescription("RX9", java.time.LocalDate.now().plusDays(3));
        one.addItem(new PrescriptionItem("Vitamin D", 1, 5.0));
        system.prepare(client, doctor, one);
        system.pay(one);
        Prescription p = one;                                       // parent reference
        assertTrue(p.canBeCollected());
    }

    // Simple fake channel: remembers the last message instead of sending it
    static class FakeChannel implements NotificationChannel {
        String last;

        public boolean deliver(String address, String text) {
            last = address + "|" + text;
            return true;
        }
    }

    @Test
    public void testBridgeNoticeUsesGivenChannel() {
        FakeChannel fake = new FakeChannel();
        assertTrue(new ReadyNotice("layla@mail.com", fake, "RX1").send());
        assertEquals("layla@mail.com|Prescription RX1 is ready for collection.", fake.last);
    }
}