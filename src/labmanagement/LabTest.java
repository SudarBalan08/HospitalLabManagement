package labmanagement;

public class LabTest {
    private static int counter = 1;
    private final int testId;
    private String testName;
    private double price;
    private int turnaroundDays; // expected days to result

    public LabTest(String testName, double price, int turnaroundDays) {
        this.testId = counter++;
        setTestName(testName);
        setPrice(price);
        setTurnaroundDays(turnaroundDays);
    }

    public int getTestId() { return testId; }

    public String getTestName() { return testName; }
    public final void setTestName(String testName) {
        if (testName == null || testName.strip().isEmpty()) throw new IllegalArgumentException("Test name required");
        this.testName = testName.strip();
    }

    public double getPrice() { return price; }
    public final void setPrice(double price) {
        if (price < 0) throw new IllegalArgumentException("Negative price not allowed");
        this.price = price;
    }

    public int getTurnaroundDays() { return turnaroundDays; }
    public final void setTurnaroundDays(int turnaroundDays) {
        if (turnaroundDays < 0) throw new IllegalArgumentException("Invalid turnaround");
        this.turnaroundDays = turnaroundDays;
    }

    @Override
    public String toString() {
        return String.format("Test[%d] %s - ₹%.2f (TAT %dd)", testId, testName, price, turnaroundDays);
    }
}
