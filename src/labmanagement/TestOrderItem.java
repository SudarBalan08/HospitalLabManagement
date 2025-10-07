package labmanagement;

public class TestOrderItem {
    private static int counter = 1;
    private final int itemId;
    private final TestOrder order;
    private final LabTest labTest;
    private ItemStatus status = ItemStatus.PENDING;
    private Sample sample; // associated sample (nullable)
    private TestResult result; // result when recorded

    public TestOrderItem(TestOrder order, LabTest labTest) {
        if (order == null || labTest == null) throw new IllegalArgumentException("Order and LabTest required");
        this.itemId = counter++;
        this.order = order;
        this.labTest = labTest;
    }

    public int getItemId() { return itemId; }
    public TestOrder getOrder() { return order; }
    public LabTest getLabTest() { return labTest; }
    public ItemStatus getStatus() { return status; }

    public Sample getSample() { return sample; }
    public void setSample(Sample sample) {
        if (sample == null) throw new IllegalArgumentException("Sample cannot be null");
        if (sample.getOrderId() != order.getOrderId() || sample.getOrderItemId() != itemId)
            throw new IllegalArgumentException("Sample must be associated with this order item");
        this.sample = sample;
        this.status = ItemStatus.SAMPLE_COLLECTED;
        order.updateStatus();
    }

    public TestResult getResult() { return result; }
    public void setResult(TestResult result) {
        if (result == null) throw new IllegalArgumentException("Result cannot be null");
        if (this.sample == null) throw new IllegalStateException("Sample not collected for this item");
        if (result.getOrderItemId() != itemId) throw new IllegalArgumentException("Result must belong to this order item");
        this.result = result;
        this.status = ItemStatus.RESULT_RECORDED;
        order.updateStatus();
    }

    @Override
    public String toString() {
        String s = String.format("Item[%d] %s - ₹%.2f - %s",
                itemId, labTest.getTestName(), labTest.getPrice(), status);
        if (sample != null) s += " [Sample collected]";
        if (result != null) s += " [Result recorded]";
        return s;
    }
}
