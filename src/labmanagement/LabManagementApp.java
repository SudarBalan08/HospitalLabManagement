package labmanagement;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class LabManagementApp {
    private static final Scanner sc = new Scanner(System.in);
    private static final List<Patient> patients = new ArrayList<>();
    private static final List<LabTest> labTests = new ArrayList<>();
    private static final List<TestOrder> orders = new ArrayList<>();
    private static final List<Invoice> invoices = new ArrayList<>();

    public static void main(String[] args) {
        seedDemoData(); // optional demo entries
        while (true) {
            showMenu();
            int choice = readInt("Choice: ");
            try {
                switch (choice) {
                    case 1 -> addPatient();
                    case 2 -> addLabTest();
                    case 3 -> createTestOrder();
                    case 4 -> collectSample();
                    case 5 -> recordResult();
                    case 6 -> generateInvoice();
                    case 7 -> recordPayment();
                    case 8 -> displayOrders();
                    case 9 -> { System.out.println("Exiting..."); sc.close(); System.exit(0); }
                    default -> System.out.println("Invalid choice");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
            System.out.println("\n---\n");
        }
    }

    private static void showMenu() {
        System.out.println("=== Hospital Lab Test Management ===");
        System.out.println("1. Add Patient");
        System.out.println("2. Add Lab Test");
        System.out.println("3. Create Test Order");
        System.out.println("4. Collect Sample");
        System.out.println("5. Record Result");
        System.out.println("6. Generate Invoice");
        System.out.println("7. Record Payment");
        System.out.println("8. Display Orders & Results");
        System.out.println("9. Exit");
    }

    private static void seedDemoData() {
        // Helpful for quick testing in Eclipse
        patients.add(new Patient("Asha Rao", 29, "Female", "9876543210"));
        patients.add(new Patient("Ravi Kumar", 43, "Male", "9988776655"));

        labTests.add(new LabTest("Complete Blood Count (CBC)", 350.00, 1));
        labTests.add(new LabTest("Lipid Profile", 600.00, 2));
        labTests.add(new LabTest("Blood Sugar (Fasting)", 120.00, 0));
    }

    private static void addPatient() {
        System.out.println("=== Add Patient ===");
        String name = readLine("Name: ");
        int age = readInt("Age: ");
        String gender = readLine("Gender: ");
        String contact = readLine("Contact: ");
        Patient p = new Patient(name, age, gender, contact);
        patients.add(p);
        System.out.println("Added: " + p);
    }

    private static void addLabTest() {
        System.out.println("=== Add Lab Test ===");
        String name = readLine("Test Name: ");
        double price = readDouble("Price (₹): ");
        int tat = readInt("Turnaround days: ");
        LabTest t = new LabTest(name, price, tat);
        labTests.add(t);
        System.out.println("Added: " + t);
    }

    private static void createTestOrder() {
        System.out.println("=== Create Test Order ===");
        if (patients.isEmpty()) { System.out.println("No patients available. Add patient first."); return; }
        printPatients();
        int pid = readInt("Enter Patient ID: ");
        Patient patient = findPatientById(pid).orElseThrow(() -> new IllegalArgumentException("Invalid patient id"));
        TestOrder order = new TestOrder(patient);

        while (true) {
            printLabTests();
            int tid = readInt("Enter LabTest ID to add (0 to finish): ");
            if (tid == 0) break;
            LabTest lt = findLabTestById(tid).orElseThrow(() -> new IllegalArgumentException("Invalid test id"));
            order.addItem(lt);
            System.out.println("Added test: " + lt.getTestName());
        }

        if (order.getItems().isEmpty()) {
            System.out.println("No items in order. Cancelling order creation.");
            return;
        }
        orders.add(order);
        System.out.println("Created: " + order);
        printOrderDetails(order);
    }

    private static void collectSample() {
        System.out.println("=== Collect Sample ===");
        if (orders.isEmpty()) { System.out.println("No orders available."); return; }
        printShortOrders();
        int oid = readInt("Enter Order ID to collect sample for: ");
        TestOrder order = findOrderById(oid).orElseThrow(() -> new IllegalArgumentException("Order not found"));
        printOrderItems(order);
        int itemId = readInt("Enter Order Item ID to collect sample for: ");
        TestOrderItem item = findOrderItemById(order, itemId).orElseThrow(() -> new IllegalArgumentException("Order item not found"));

        if (item.getStatus() != ItemStatus.PENDING) {
            System.out.println("Sample already collected or result recorded for this item.");
            return;
        }
        String collector = readLine("Collected by (staff name): ");
        String type = readLine("Sample type (e.g., Blood, Urine): ");
        Sample sample = new Sample(order.getOrderId(), item.getItemId(), collector, type);
        item.setSample(sample); // enforces association
        System.out.println("Sample collected: " + sample);
    }

    private static void recordResult() {
        System.out.println("=== Record Result ===");
        if (orders.isEmpty()) { System.out.println("No orders available."); return; }
        printShortOrders();
        int oid = readInt("Enter Order ID: ");
        TestOrder order = findOrderById(oid).orElseThrow(() -> new IllegalArgumentException("Order not found"));
        printOrderItems(order);
        int itemId = readInt("Enter Order Item ID to record result for: ");
        TestOrderItem item = findOrderItemById(order, itemId).orElseThrow(() -> new IllegalArgumentException("Order item not found"));
        if (item.getStatus() == ItemStatus.PENDING) {
            System.out.println("Sample not collected yet for this item. Business rule: collect sample before recording result.");
            return;
        }
        if (item.getStatus() == ItemStatus.RESULT_RECORDED) {
            System.out.println("Result already recorded for this item.");
            return;
        }
        String value = readLine("Result value/text: ");
        String unit = readLine("Unit (leave blank if n/a): ");
        String remarks = readLine("Remarks (optional): ");
        String recorder = readLine("Recorded by (staff name): ");
        TestResult result = new TestResult(item.getItemId(), value, unit, remarks, recorder);
        item.setResult(result); // enforces linkage to sample and item
        System.out.println("Recorded: " + result);
    }

    private static void generateInvoice() {
        System.out.println("=== Generate Invoice ===");
        if (orders.isEmpty()) { System.out.println("No orders available."); return; }
        printShortOrders();
        int oid = readInt("Enter Order ID to invoice: ");
        TestOrder order = findOrderById(oid).orElseThrow(() -> new IllegalArgumentException("Order not found"));
        Invoice invoice = new Invoice(order);
        invoices.add(invoice);
        order.updateStatus();
        System.out.println("Invoice created:\n" + invoice.summary());
    }

    private static void recordPayment() {
        System.out.println("=== Record Payment ===");
        if (invoices.isEmpty()) { System.out.println("No invoices available. Generate invoice first."); return; }
        printInvoices();
        int invId = readInt("Enter Invoice ID to pay: ");
        Invoice inv = findInvoiceById(invId).orElseThrow(() -> new IllegalArgumentException("Invoice not found"));
        if (inv.isPaid()) {
            System.out.println("Invoice already paid.");
            return;
        }
        String mode = readLine("Payment Mode (Cash/UPI/Card): ");
        // We simulate immediate payment; in real-world we'd validate transaction.
        inv.recordPayment();
        inv.getOrder().updateStatus();
        System.out.println("Payment recorded. Invoice closed:\n" + inv.summary());
    }

    private static void displayOrders() {
        System.out.println("=== Display Orders & Results ===");
        if (orders.isEmpty()) { System.out.println("No orders."); return; }
        for (TestOrder order : orders) {
            System.out.println(order);
            printOrderItems(order);
            System.out.println("Subtotal: ₹" + String.format("%.2f", order.calculateSubtotal()));
            System.out.println();
        }
    }

    // ---------- helpers & finders ----------
    private static Optional<Patient> findPatientById(int id) {
        return patients.stream().filter(p -> p.getPatientId() == id).findFirst();
    }

    private static Optional<LabTest> findLabTestById(int id) {
        return labTests.stream().filter(t -> t.getTestId() == id).findFirst();
    }

    private static Optional<TestOrder> findOrderById(int id) {
        return orders.stream().filter(o -> o.getOrderId() == id).findFirst();
    }

    private static Optional<Invoice> findInvoiceById(int id) {
        return invoices.stream().filter(i -> i.getInvoiceId() == id).findFirst();
    }

    private static Optional<TestOrderItem> findOrderItemById(TestOrder order, int itemId) {
        return order.getItems().stream().filter(it -> it.getItemId() == itemId).findFirst();
    }

    // ---------- print utilities ----------
    private static void printPatients() {
        System.out.println("Patients:");
        for (Patient p : patients) System.out.println(p);
    }

    private static void printLabTests() {
        System.out.println("Lab Tests:");
        for (LabTest t : labTests) System.out.println(t);
    }

    private static void printShortOrders() {
        System.out.println("Orders:");
        for (TestOrder o : orders) System.out.println(String.format("Order[%d] Patient:%s Status:%s Items:%d",
                o.getOrderId(), o.getPatient().getName(), o.getStatus(), o.getItems().size()));
    }

    private static void printOrderDetails(TestOrder order) {
        System.out.println("Order details for Order ID: " + order.getOrderId());
        printOrderItems(order);
    }

    private static void printOrderItems(TestOrder order) {
        System.out.println("Items:");
        for (TestOrderItem it : order.getItems()) {
            System.out.println(it);
            if (it.getSample() != null) System.out.println("   " + it.getSample());
            if (it.getResult() != null) System.out.println("   " + it.getResult());
        }
    }

    private static void printInvoices() {
        System.out.println("Invoices:");
        for (Invoice inv : invoices) System.out.println(inv.summary());
    }

    // ---------- input helpers with simple validation ----------
    private static String readLine(String prompt) {
        System.out.print(prompt);
        String line = sc.nextLine();
        while (line == null || line.strip().isEmpty()) {
            System.out.println("Input required.");
            System.out.print(prompt);
            line = sc.nextLine();
        }
        return line;
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine();
            try {
                int val = Integer.parseInt(line.trim());
                return val;
            } catch (NumberFormatException ex) {
                System.out.println("Enter a valid integer.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine();
            try {
                double val = Double.parseDouble(line.trim());
                return val;
            } catch (NumberFormatException ex) {
                System.out.println("Enter a valid number.");
            }
        }
    }
}
