package labmanagement;

import java.time.LocalDateTime;

public class Sample {
    private static int counter = 1;
    private final int sampleId;
    private final int orderId;
    private final int orderItemId;
    private final String collectedBy;
    private final LocalDateTime collectedAt;
    private final String sampleType; // e.g., Blood, Urine

    public Sample(int orderId, int orderItemId, String collectedBy, String sampleType) {
        if (collectedBy == null || collectedBy.strip().isEmpty()) throw new IllegalArgumentException("Collector required");
        if (sampleType == null || sampleType.strip().isEmpty()) throw new IllegalArgumentException("Sample type required");
        this.sampleId = counter++;
        this.orderId = orderId;
        this.orderItemId = orderItemId;
        this.collectedBy = collectedBy.strip();
        this.collectedAt = LocalDateTime.now();
        this.sampleType = sampleType.strip();
    }

    public int getSampleId() { return sampleId; }
    public int getOrderId() { return orderId; }
    public int getOrderItemId() { return orderItemId; }
    public String getCollectedBy() { return collectedBy; }
    public LocalDateTime getCollectedAt() { return collectedAt; }
    public String getSampleType() { return sampleType; }

    @Override
    public String toString() {
        return String.format("Sample[%d] Order:%d Item:%d Type:%s CollectedBy:%s At:%s",
                sampleId, orderId, orderItemId, sampleType, collectedBy, collectedAt.toString());
    }
}
