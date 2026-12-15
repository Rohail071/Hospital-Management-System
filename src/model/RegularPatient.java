
package hospital.model;

public class RegularPatient extends Patient {

    private static final long serialVersionUID = 1L;

    private String illness;

    public RegularPatient(String patientId, String name, int age,
                          String gender, String phoneNumber,
                          String illness) {

        super(patientId, name, age, gender, phoneNumber);
        this.illness = illness;
    }

    public String getIllness() {
        return illness;
    }

    @Override
    public void displayPatientDetails() {
        System.out.println("Regular Patient");
        System.out.println("Patient ID: " + getPatientId());
        System.out.println("Name: " + getName());
        System.out.println("Age: " + getAge());
        System.out.println("Gender: " + getGender());
        System.out.println("Phone: " + getPhoneNumber());
        System.out.println("Illness: " + illness);
    }

    @Override
    public int calculateTreatmentPriority() {
        return 1;
    }
}
