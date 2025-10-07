package labmanagement;

public class Patient {
    private static int counter = 1;
    private final int patientId;
    private String name;
    private int age;
    private String gender;
    private String contact;

    public Patient(String name, int age, String gender, String contact) {
        this.patientId = counter++;
        setName(name);
        setAge(age);
        setGender(gender);
        setContact(contact);
    }

    public int getPatientId() { return patientId; }

    public String getName() { return name; }
    public final void setName(String name) {
        if (name == null || name.strip().isEmpty()) throw new IllegalArgumentException("Name required");
        this.name = name.strip();
    }

    public int getAge() { return age; }
    public final void setAge(int age) {
        if (age <= 0 || age > 150) throw new IllegalArgumentException("Invalid age");
        this.age = age;
    }

    public String getGender() { return gender; }
    public final void setGender(String gender) {
        if (gender == null || gender.strip().isEmpty()) throw new IllegalArgumentException("Gender required");
        this.gender = gender.strip();
    }

    public String getContact() { return contact; }
    public final void setContact(String contact) {
        if (contact == null || contact.strip().isEmpty()) throw new IllegalArgumentException("Contact required");
        this.contact = contact.strip();
    }

    @Override
    public String toString() {
        return String.format("Patient[%d] %s, Age:%d, Gender:%s, Contact:%s",
                patientId, name, age, gender, contact);
    }
}
