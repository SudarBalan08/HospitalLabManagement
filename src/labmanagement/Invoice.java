package labmanagement;

import java.time.LocalDateTime;
import java.util.Locale;

public class Invoice {
    private static int counter = 1;
    private final int invoiceId;
    private final TestOrder order;
    private final LocalDateTime createdAt;
    private double subtotal;
    private double taxPercent = 0.05; // 5% tax by default
    private double taxAmount;
    private double total;
    private boolean paid;
    private LocalDateTime paidAt;

    public Invoice(TestOrder order) {
        if (order == null) throw new IllegalArgumentException("Order required");
        this.invoiceId = counter++;
        this.order = order;
        this.createdAt = LocalDateTime.now();
        computeTotals();
    }

    public int getInvoiceId() { return invoiceId; }
    public TestOrder getOrder() { return order; }
    public double getSubtotal() { return subtotal; }
    public double getTaxAmount() { return taxAmount; }
    public double getTotal() { return total; }
    public boolean isPaid() { return paid; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getPaidAt() { return paidAt; }

    private void computeTotals() {
        subtotal = order.calculateSubtotal();
        taxAmount = subtotal * taxPercent;
        total = subtotal + taxAmount;
    }

    public void recordPayment() {
        if (paid) throw new IllegalStateException("Invoice already paid");
        paid = true;
        paidAt = LocalDateTime.now();
    }

    public String summary() {
        return String.format(Locale.ENGLISH,
                "Invoice[%d] Order[%d] Patient:%s\nCreated:%s\nSubtotal: ₹%.2f\nTax(%.2f%%): ₹%.2f\nTotal: ₹%.2f\nPaid: %s%s",
                invoiceId,
                order.getOrderId(),
                order.getPatient().getName(),
                createdAt.toString(),
                subtotal,
                taxPercent * 100,
                taxAmount,
                total,
                paid ? "YES" : "NO",
                paid ? (" (at " + paidAt + ")") : ""
        );
    }

    @Override
    public String toString() {
        return summary();
    }
}
