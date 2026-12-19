public class RepeatPrescription extends Prescription {
    private int repeatsRemaining;

    public RepeatPrescription(String id, int repeatsRemaining) {
        super(id);
        if (repeatsRemaining < 0) {              // OCL inv: repeatsRemaining >= 0
            throw new IllegalArgumentException("Invariant failed: repeats cannot be negative");
        }
        this.repeatsRemaining = repeatsRemaining;
    }

    public int getRepeatsRemaining() { return repeatsRemaining; }

    @Override
    public boolean canBeCollected() {
        return getStatus() == Status.READY && isPaid() && repeatsRemaining > 0;
    }

    @Override
    public void markCollected() {
        if (!canBeCollected()) {                 // OCL pre
            throw new IllegalStateException("Pre-condition failed: must be READY, paid, repeats left");
        }
        int before = repeatsRemaining;           // plays the role of repeatsRemaining@pre
        super.markCollected();
        repeatsRemaining--;
        if (repeatsRemaining != before - 1 || getStatus() != Status.COLLECTED) {   // OCL post
            throw new IllegalStateException("Post-condition failed");
        }
    }

    @Override
    public String describe() {
        return "Repeat prescription " + getId() + " (" + repeatsRemaining + " repeats left, "
                + getStatus() + ")";
    }
}