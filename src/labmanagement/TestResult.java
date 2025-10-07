package labmanagement;

import java.time.LocalDateTime;

public class TestResult {
    private static int counter = 1;
    private final int resultId;
    private final int orderItemId;
    private final String value; // textual or numeric
    private final String unit; // optional
    private final String remarks;
    private final String recordedBy;
    private final LocalDateTime recordedAt;

    public TestResult(int orderItemId, String value, String unit, String remarks, String recordedBy) {
        if (value == null || value.strip().isEmpty()) throw new IllegalArgumentException("Value required");
        if (recordedBy == null || recordedBy.strip().isEmpty()) throw new IllegalArgumentException("Recorder required");
        this.resultId = counter++;
        this.orderItemId = orderItemId;
        this.value = value.strip();
        this.unit = (unit == null) ? "" : unit.strip();
        this.remarks = (remarks == null) ? "" : remarks.strip();
        this.recordedBy = recordedBy.strip();
        this.recordedAt = LocalDateTime.now();
    }

    public int getResultId() { return resultId; }
    public int getOrderItemId() { return orderItemId; }
    public String getValue() { return value; }
    public String getUnit() { return unit; }
    public String getRemarks() { return remarks; }
    public String getRecordedBy() { return recordedBy; }
    public LocalDateTime getRecordedAt() { return recordedAt; }

    @Override
    public String toString() {
        return String.format("Result[%d] Item:%d => %s %s (By:%s at %s) Remarks:%s",
                resultId, orderItemId, value, (unit.isEmpty() ? "" : unit), recordedBy, recordedAt.toString(), remarks);
    }
}
