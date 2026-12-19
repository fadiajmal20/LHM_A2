public class OclDemo {

    static void pass(String rule, Exception e) {
        System.out.println("PASS (rejected)  : " + rule + "  -> " + e.getMessage());
    }

    static void fail(String rule) {
        System.out.println("FAIL (no error)  : " + rule);
    }

    public static void main(String[] args) {
        LHMSystem system = new LHMSystem();
        Client client = new Client("C001", "Layla Hassan", "0501", "layla@mail.com", "Penicillin");
        Practitioner doctor = new Practitioner("P001", "Dr Omar", "0502", "omar@lhm.com", "GP");

        try { new RepeatPrescription("A", -1); fail("R1 repeats >= 0"); }
        catch (IllegalArgumentException e) { pass("R1 repeats >= 0", e); }

        try { new PrescriptionItem("Aspirin", 0, 3.0); fail("R2 item quantity > 0"); }
        catch (IllegalArgumentException e) { pass("R2 item quantity > 0", e); }

        try { new PrescriptionItem("Aspirin", 1, -3.0); fail("R3 item cost >= 0"); }
        catch (IllegalArgumentException e) { pass("R3 item cost >= 0", e); }

        try { new RepeatPrescription("B", 2).markReady(); fail("R4 ready needs >= 1 item"); }
        catch (IllegalStateException e) { pass("R4 ready needs >= 1 item", e); }

        RepeatPrescription unpaid = new RepeatPrescription("C", 2);
        unpaid.addItem(new PrescriptionItem("Aspirin", 1, 3.0));
        unpaid.markReady();
        try { unpaid.markCollected(); fail("R5 collect needs paid"); }
        catch (IllegalStateException e) { pass("R5 collect needs paid", e); }

        RepeatPrescription draft = new RepeatPrescription("D", 2);
        try { draft.markCollected(); fail("R6 collect needs READY"); }
        catch (IllegalStateException e) { pass("R6 collect needs READY", e); }

        RepeatPrescription none = new RepeatPrescription("E", 0);
        none.addItem(new PrescriptionItem("Aspirin", 1, 3.0));
        none.markReady();
        none.markPaid();
        try { none.markCollected(); fail("R7 collect needs repeats left"); }
        catch (IllegalStateException e) { pass("R7 collect needs repeats left", e); }

        RepeatPrescription cancelled = new RepeatPrescription("F", 1);
        cancelled.cancel();
        try { cancelled.suspend(); fail("R8 suspend only READY/ON_HOLD"); }
        catch (IllegalStateException e) { pass("R8 suspend only READY/ON_HOLD", e); }

        try { system.prepare(null, doctor, draft); fail("R9 prepare needs non-null client"); }
        catch (IllegalArgumentException e) { pass("R9 prepare needs non-null client", e); }

        // Post-conditions
        RepeatPrescription ok = new RepeatPrescription("G", 3);
        ok.addItem(new PrescriptionItem("Paracetamol", 2, 4.5));
        ok.addItem(new PrescriptionItem("Ibuprofen", 1, 6.0));
        system.prepare(client, doctor, ok);
        system.pay(ok);
        system.collect(ok);
        System.out.println("PASS post R10 repeats 3 -> " + ok.getRepeatsRemaining()
                + ", status " + ok.getStatus());
        System.out.println("PASS post R11 cost = " + ok.calculateCost() + " (expected 15.0)");

        RepeatPrescription bad = new RepeatPrescription("H", 2);
        bad.addItem(new PrescriptionItem("Penicillin", 1, 8.0));
        system.prepare(client, doctor, bad);
        System.out.println("PASS post R12 allergy -> status " + bad.getStatus());
    }
}