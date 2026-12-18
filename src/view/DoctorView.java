package hospital.view;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.beans.property.SimpleStringProperty;
import model.Hospital;
import model.Doctor;
import persistence.HospitalPersistence;

public class DoctorView {
    private Hospital hospital;

    private VBox root = new VBox(20);
    private Label heading = new Label("Doctor Management");

    private TextField idField = new TextField();
    private TextField nameField = new TextField();
    private TextField specialField = new TextField();
    private TextField phoneField = new TextField();

    private Button registerBtn = new Button("Register Doctor");
    private Button searchBtn = new Button("Search Doctor");
    private Button deleteBtn = new Button("Delete Selected Doctor");

    private TextField searchDoctor = new TextField();

    private TableView<Doctor> doctorTable = new TableView<>();

    public DoctorView(Hospital hospital) {

        this.hospital = hospital;

        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        idField.setPromptText("Doctor ID");
        nameField.setPromptText("Doctor Name");
        specialField.setPromptText("Specialisation");
        phoneField.setPromptText("Phone Number");
        phoneField.textProperty().addListener((observable, oldValue, newValue) -> {

            String cleaned = newValue.replaceAll("[^0-9]", "");

            if (cleaned.length() > 11) {
                cleaned = cleaned.substring(0, 11);
            }

            if (!newValue.equals(cleaned)) {
                phoneField.setText(cleaned);
            }
        });

        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(15);

        form.add(idField, 0, 0);
        form.add(nameField, 1, 0);
        form.add(specialField, 0, 1);
        form.add(phoneField, 1, 1);
        Label tableHeading = new Label("Registered Doctors");
        registerBtn.setOnAction(e -> registerDoctor());
        deleteBtn.setOnAction(e -> deleteSelectedDoctor());
        searchDoctor.setPromptText("Enter Doctor ID");
        searchBtn.setOnAction(e -> searchDoctor());
        root.getChildren().addAll(
                heading,
                form,
                registerBtn,
                searchDoctor,
                searchBtn,
                tableHeading,
                doctorTable,
                deleteBtn);
        root.setPadding(new Insets(25));
        doctorTable.setPrefHeight(350);
        setupDoctorTable();
        refreshDoctorTable();
    }

    private void registerDoctor() {
        try {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String specialization = specialField.getText().trim();
            String phone = phoneField.getText().trim();
            if (id.isEmpty() || name.isEmpty() || specialization.isEmpty() || phone.isEmpty()) {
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
            Doctor doctor = new Doctor(id, name, specialization, phone);
            if (hospital.addDoctor(doctor)) {
                showAlert(Alert.AlertType.INFORMATION,
                        "Success",
                        "Doctor registered successfully!");
                clearForm();
                refreshDoctorTable();
            } else {
                showAlert(Alert.AlertType.ERROR,
                        "Registration Failed",
                        "Doctor already exists or registration failed.");
            }
        } catch (IllegalArgumentException ex) {

            showAlert(Alert.AlertType.ERROR,
                    "Invalid Doctor",
                    ex.getMessage());
        }
    }

    private void searchDoctor() {
        String id = searchDoctor.getText().trim();
        if (id.isEmpty()) {
            showAlert(Alert.AlertType.ERROR,
                    "Validation Error",
                    "Please enter a Doctor ID.");
            return;
        }
        Doctor doctor = hospital.findDoctor(id);
        if (doctor != null) {
            showAlert(Alert.AlertType.INFORMATION,
                    "Doctor Found",
                    "Name: " + doctor.getName()
                            + "\nSpecialization: " + doctor.getSpecialization()
                            + "\nPhone: " + doctor.getPhoneNumber());

        } else {

            showAlert(Alert.AlertType.ERROR,
                    "Not Found",
                    "Doctor not found!");
        }
    }

    private void deleteSelectedDoctor() {
        Doctor selectedDoctor = doctorTable.getSelectionModel().getSelectedItem();

        if (selectedDoctor == null) {
            showAlert(Alert.AlertType.WARNING,
                    "No Doctor Selected",
                    "Please select a doctor from the table first.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Doctor Deletion");
        confirmation.setHeaderText("Delete doctor: " + selectedDoctor.getName());
        confirmation.setContentText(
                "Are you sure you want to permanently delete doctor ID "
                        + selectedDoctor.getDoctorId() + "?");

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            boolean removed = hospital.removeDoctor(selectedDoctor.getDoctorId());

            if (removed) {
                refreshDoctorTable();
                boolean saved = new HospitalPersistence().saveHospital(hospital);

                showAlert(Alert.AlertType.INFORMATION,
                        "Doctor Deleted",
                        saved
                                ? "Doctor deleted and changes saved successfully."
                                : "Doctor deleted, but saving failed. Check the application console.");
            } else {
                showAlert(Alert.AlertType.ERROR,
                        "Deletion Failed",
                        "This doctor cannot be deleted because they supervise a ward. "
                                + "Assign another doctor to that ward first.");
            }
        }
    }

    private void setupDoctorTable() {
        TableColumn<Doctor, String> idCol = new TableColumn<>("Doctor ID");

        idCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDoctorId()));

        TableColumn<Doctor, String> nameCol = new TableColumn<>("Name");

        nameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));

        TableColumn<Doctor, String> specializationCol = new TableColumn<>("Specialization");

        specializationCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSpecialization()));

        TableColumn<Doctor, String> phoneCol = new TableColumn<>("Phone");

        phoneCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPhoneNumber()));
        doctorTable.getColumns().setAll(
                idCol,
                nameCol,
                specializationCol,
                phoneCol);
    }

    private void refreshDoctorTable() {
        doctorTable.getItems().setAll(
                hospital.getDoctors());
    }

    private void clearForm() {
        idField.clear();
        nameField.clear();
        specialField.clear();
        phoneField.clear();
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
