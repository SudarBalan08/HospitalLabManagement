package labmanagement;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TestOrder {
    private static int counter = 1;
    private final int orderId;
    private final Patient patient;
    private final LocalDateTime orderDate;
    private final List<TestOrderItem> items = new ArrayList<>();
    private OrderStatus status = OrderStatus.CREATED;

    public TestOrder(Patient patient) {
        if (patient == null) throw new IllegalArgumentException("Patient required");
        this.orderId = counter++;
        this.patient = patient;
        this.orderDate = LocalDateTime.now();
    }

    public int getOrderId() { return orderId; }
    public Patient getPatient() { return patient; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public List<TestOrderItem> getItems() { return items; }
    public OrderStatus getStatus() { return status; }

    public void addItem(LabTest test) {
        if (test == null) throw new IllegalArgumentException("Test required");
        TestOrderItem item = new TestOrderItem(this, test);
        items.add(item);
        updateStatus();
    }

    public void updateStatus() {
        boolean allSampled = items.stream().allMatch(i -> i.getStatus() == ItemStatus.SAMPLE_COLLECTED || i.getStatus() == ItemStatus.RESULT_RECORDED);
        boolean allResulted = items.stream().allMatch(i -> i.getStatus() == ItemStatus.RESULT_RECORDED);
        if (allResulted && !items.isEmpty()) status = OrderStatus.RESULTS_RECORDED;
        else if (allSampled && !items.isEmpty()) status = OrderStatus.SAMPLES_COLLECTED;
        else if (!items.isEmpty()) status = OrderStatus.CREATED;
    }

    public double calculateSubtotal() {
        return items.stream().mapToDouble(i -> i.getLabTest().getPrice()).sum();
    }

    @Override
    public String toString() {
        return String.format("Order[%d] for Patient[%d] %s - %s - Items:%d",
                orderId, patient.getPatientId(), patient.getName(), status, items.size());
    }
}
