import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Prescription {
    public enum Status { DRAFT, ON_HOLD, READY, COLLECTED, SUSPENDED, CANCELLED }

    private final String id;
    private Status status = Status.DRAFT;
    private boolean paid = false;
    private final List<PrescriptionItem> items = new ArrayList<>();   // composition

    protected Prescription(String id) { this.id = id; }

    public void addItem(PrescriptionItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item is required");
        }
        items.add(item);
    }

    public double calculateCost() {
        double total = 0;
        for (PrescriptionItem i : items) {
            total += i.getCost();
        }
        return total;
    }

    public void hold()          { status = Status.ON_HOLD; }

    public void markReady() {
        if (items.isEmpty()) {                   // OCL pre: items->size() >= 1
            throw new IllegalStateException("Pre-condition failed: at least 1 item needed");
        }
        status = Status.READY;
    }

    public void markPaid()      { paid = true; }
    public void markCollected() { status = Status.COLLECTED; }

    public void suspend() {
        if (status != Status.READY && status != Status.ON_HOLD) {   // OCL pre
            throw new IllegalStateException("Pre-condition failed: only READY or ON_HOLD can be suspended");
        }
        status = Status.SUSPENDED;
    }

    public void cancel()        { status = Status.CANCELLED; }

    public String getId()                   { return id; }
    public Status getStatus()               { return status; }
    public boolean isPaid()                 { return paid; }
    public List<PrescriptionItem> getItems() { return Collections.unmodifiableList(items); }

    public abstract boolean canBeCollected();    // subclasses decide
    public abstract String describe();
}