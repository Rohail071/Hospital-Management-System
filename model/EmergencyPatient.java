
package hospital.model;

public class EmergencyPatient extends Patient {

    private static final long serialVersionUID = 1L;

    private int emergencyLevel;
    private String condition;

    public EmergencyPatient(String patientId, String name, int age,
                            String gender, String phoneNumber,
                            int emergencyLevel, String condition) {

        super(patientId, name, age, gender, phoneNumber);

        if (emergencyLevel < 1 || emergencyLevel > 5) {
            throw new IllegalArgumentException(
                "Emergency level must be between 1 and 5."
            );
        }

        this.emergencyLevel = emergencyLevel;
        this.condition = condition;
    }

    public int getEmergencyLevel() {
        return emergencyLevel;
    }

    public String getCondition() {
        return condition;
    }

    @Override
    public void displayPatientDetails() {
        System.out.println("Emergency Patient");
        System.out.println("Patient ID: " + getPatientId());
        System.out.println("Name: " + getName());
        System.out.println("Age: " + getAge());
        System.out.println("Gender: " + getGender());
        System.out.println("Phone: " + getPhoneNumber());
        System.out.println("Emergency Level: " + emergencyLevel);
        System.out.println("Condition: " + condition);
    }

    @Override
    public int calculateTreatmentPriority() {
        return emergencyLevel + 1;
    }
}
