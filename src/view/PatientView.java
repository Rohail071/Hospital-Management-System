
package hospital.view;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.beans.property.SimpleStringProperty;

import model.Hospital;
import model.Patient;
import model.RegularPatient;
import model.EmergencyPatient;
import persistence.HospitalPersistence;

public class PatientView {

    private Hospital hospital;

    private VBox root = new VBox(20);
    private Label heading = new Label("Patient Management");

    private TextField idField = new TextField();
    private TextField nameField = new TextField();
    private TextField ageField = new TextField();
    private TextField illnessField = new TextField();
    private TextField phoneField = new TextField();

    private ComboBox<String> gender = new ComboBox<>();
    private ComboBox<String> patientType = new ComboBox<>();
    private TextField emergencyLevelField = new TextField();

    private Button registerBtn = new Button("Register Patient");
    private Button deleteBtn = new Button("Delete Selected Patient");

    private TableView<Patient> patientTable = new TableView<>();

    public PatientView(Hospital hospital) {

        this.hospital = hospital;

        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        idField.setPromptText("Patient ID");
        nameField.setPromptText("Patient Name");
        ageField.setPromptText("Age");
        illnessField.setPromptText("Illness");
        phoneField.setPromptText("Phone Number");
        gender.getItems().addAll("Male", "Female", "Others");
        gender.setPromptText("Select Gender");
        phoneField.textProperty().addListener((observable, oldValue, newValue) -> {
            String cleaned = newValue.replaceAll("[^0-9]", "");

            if (cleaned.length() > 11) {
                cleaned = cleaned.substring(0, 11);
            }
            if (!newValue.equals(cleaned)) {
                phoneField.setText(cleaned);
            }
        });
        patientType.getItems().addAll("Regular", "Emergency");
        patientType.setPromptText("Select Patient Type");
        emergencyLevelField.setPromptText("Emergency Level (1-5)");
        emergencyLevelField.setDisable(true);
        patientType.setOnAction(e -> {
            boolean emergency = "Emergency".equals(patientType.getValue());
            emergencyLevelField.setDisable(!emergency);
            if (!emergency) {
                emergencyLevelField.clear();
            }
        });
        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(15);
        form.add(idField, 0, 0);
        form.add(nameField, 1, 0);
        form.add(ageField, 0, 1);
        form.add(illnessField, 1, 1);
        form.add(patientType, 0, 2);
        form.add(emergencyLevelField, 1, 2);
        form.add(gender, 0, 3);
        form.add(phoneField, 1, 3);
        registerBtn.setOnAction(e -> registerPatient());
        deleteBtn.setOnAction(e -> deleteSelectedPatient());
        Label tableHeading = new Label("Registered Patients");
        root.getChildren().addAll(
                heading,
                form,
                registerBtn,
                tableHeading,
                patientTable,
                deleteBtn);
        root.setPadding(new Insets(25));
        patientTable.setPrefHeight(350);
        setupPatientTable();
        refreshPatientTable();
    }

    private void registerPatient() {
        try {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String ageText = ageField.getText().trim();
            String selectedGender = gender.getValue();
            String phone = phoneField.getText().trim();
            String illness = illnessField.getText().trim();
            String type = patientType.getValue();
            if (id.isEmpty() || name.isEmpty() || ageText.isEmpty()
                    || selectedGender == null || phone.isEmpty()
                    || illness.isEmpty() || type == null) {
                showAlert(Alert.AlertType.ERROR,
                        "Validation Error",
                        "Please fill all required fields.");
                return;
            }
            if (!phone.matches("\\d{11}")) {
                showAlert(Alert.AlertType.ERROR,
                        "Invalid Mobile Number",
                        "Mobile number must contain exactly 11 digits.");
                return;
            }
            if ("Emergency".equals(type) && emergencyLevelField.getText().trim().isEmpty()) {
                showAlert(Alert.AlertType.ERROR,
                        "Validation Error",
                        "Please enter emergency level.");
                return;
            }
            int age = Integer.parseInt(ageText);
            if (age <= 0) {
                showAlert(Alert.AlertType.ERROR,
                        "Validation Error",
                        "Age must be greater than zero.");
                return;
            }
            Patient patient;
            if ("Regular".equals(type)) {
                patient = new RegularPatient(id, name, age, selectedGender, phone, illness);
            } else {
                int level = Integer.parseInt(emergencyLevelField.getText().trim());
                patient = new EmergencyPatient(id, name, age, selectedGender, phone, level, illness);
            }
            if (hospital.addPatient(patient)) {
                showAlert(Alert.AlertType.INFORMATION,
                        "Success",
                        "Patient registered successfully.");
                clearForm();
                refreshPatientTable();
            } else {
                showAlert(Alert.AlertType.ERROR,
                        "Registration Failed",
                        "Patient could not be registered. Check whether the ID already exists.");
            }
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.ERROR,
                    "Invalid Input",
                    "Age and emergency level must be valid numbers.");
        } catch (IllegalArgumentException ex) {
            showAlert(Alert.AlertType.ERROR,
                    "Invalid Patient",
                    ex.getMessage());
        }
    }

    private void deleteSelectedPatient() {
        Patient selectedPatient = patientTable.getSelectionModel().getSelectedItem();

        if (selectedPatient == null) {
            showAlert(Alert.AlertType.WARNING,
                    "No Patient Selected",
                    "Please select a patient from the table first.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Patient Deletion");
        confirmation.setHeaderText("Delete patient: " + selectedPatient.getName());
        confirmation.setContentText(
                "Are you sure you want to permanently delete patient ID "
                        + selectedPatient.getPatientId() + "?");

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            boolean removed = hospital.removePatient(selectedPatient.getPatientId());

            if (removed) {
                refreshPatientTable();
                boolean saved = new HospitalPersistence().saveHospital(hospital);

                showAlert(Alert.AlertType.INFORMATION,
                        "Patient Deleted",
                        saved
                                ? "Patient deleted and changes saved successfully."
                                : "Patient deleted, but saving failed. Check the application console.");
            } else {
                showAlert(Alert.AlertType.ERROR,
                        "Deletion Failed",
                        "The patient could not be deleted.");
            }
        }
    }

    private void setupPatientTable() {
        TableColumn<Patient, String> idCol = new TableColumn<>("Patient ID");
        idCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPatientId()));
        TableColumn<Patient, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        TableColumn<Patient, String> ageCol = new TableColumn<>("Age");
        ageCol.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getAge())));
        TableColumn<Patient, String> genderCol = new TableColumn<>("Gender");
        genderCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getGender()));
        TableColumn<Patient, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPhoneNumber()));
        TableColumn<Patient, String> typeCol = new TableColumn<>("Patient Type");
        typeCol.setCellValueFactory(data -> {
            Patient patient = data.getValue();
            if (patient instanceof EmergencyPatient) {
                return new SimpleStringProperty("Emergency");
            }
            return new SimpleStringProperty("Regular");
        });
        TableColumn<Patient, String> levelCol = new TableColumn<>("Emergency Level");
        levelCol.setCellValueFactory(data -> {
            Patient patient = data.getValue();

            if (patient instanceof EmergencyPatient) {
                EmergencyPatient emergency = (EmergencyPatient) patient;

                return new SimpleStringProperty(
                        String.valueOf(emergency.getEmergencyLevel()));
            }

            return new SimpleStringProperty("-");
        });
        patientTable.getColumns().setAll(
                idCol, nameCol, ageCol, genderCol,
                phoneCol, typeCol, levelCol);
    }

    private void refreshPatientTable() {
        patientTable.getItems().setAll(hospital.getPatients());
    }

    private void clearForm() {

        idField.clear();
        nameField.clear();
        ageField.clear();
        gender.setValue(null);
        phoneField.clear();
        illnessField.clear();
        emergencyLevelField.clear();

        patientType.setValue(null);
        emergencyLevelField.setDisable(true);
    }

    private void showAlert(
            Alert.AlertType type,
            String title,
            String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public VBox getRoot() {
        return root;
    }
}
