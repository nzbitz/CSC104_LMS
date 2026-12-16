package model;

// Fee charged when a returned book is damaged (Figure 2: DamageFee)
public class DamageFee {
    private String feeId;
    private BorrowRecord record;
    private String damageNotes;
    private double amount;
    private String status;   // "Unpaid" or "Paid"

    public DamageFee(String feeId, BorrowRecord record, String damageNotes, double amount) {
        this.feeId = feeId;
        this.record = record;
        this.damageNotes = damageNotes;
        this.status = "Unpaid";
        setAmount(amount);
    }

    public String getFeeId() { return feeId; }
    public BorrowRecord getRecord() { return record; }
    public String getDamageNotes() { return damageNotes; }
    public double getAmount() { return amount; }
    public String getStatus() { return status; }

    public boolean isPaid() {
        return "Paid".equals(status);
    }

    public void setAmount(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Damage fee must be more than 0.");
        }
        this.amount = amount;
    }

    public void markPaid() {
        status = "Paid";
    }
}
