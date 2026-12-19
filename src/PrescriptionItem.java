public class PrescriptionItem {
    private final String medicineName;
    private final int quantity;
    private final double unitCost;

    public PrescriptionItem(String medicineName, int quantity, double unitCost) {
        if (quantity <= 0 || unitCost < 0) {
            throw new IllegalArgumentException("Invalid quantity or cost");
        }
        this.medicineName = medicineName;
        this.quantity = quantity;
        this.unitCost = unitCost;
    }

    public String getMedicineName() { return medicineName; }
    public double getCost()         { return quantity * unitCost; }
}