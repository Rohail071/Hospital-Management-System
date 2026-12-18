package hospital.view;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.beans.property.SimpleStringProperty;
import model.Hospital;
import model.Patient;
import model.Ward;
import model.RegularPatient;
import model.EmergencyPatient;

public class SearchView {
    private Hospital hospital;
    private VBox root = new VBox(20);
    private Label heading = new Label("Search & Reports");
    private TextField patientIdField = new TextField();
    private Button searchPatientBtn = new Button("Search Patient");
    private TextField illnessField = new TextField();
    private Button searchIllnessBtn = new Button("Search Illness");
    private Button emergencyBtn = new Button("Show Emergency Patients");
    private TextField wardIdField = new TextField();
    private Button countPatientsBtn = new Button("Count Patients");
    private TableView<String> resultTable = new TableView<>();
    public SearchView(Hospital hospital) {
        this.hospital = hospital;
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        patientIdField.setPromptText("Enter Patient ID");
        GridPane patientSearch = new GridPane();
        patientSearch.setHgap(15);
        patientSearch.add(patientIdField, 0, 0);
        patientSearch.add(searchPatientBtn, 1, 0);
        illnessField.setPromptText("Enter Illness / Condition");

        GridPane illnessSearch = new GridPane();
        illnessSearch.setHgap(15);
        illnessSearch.add(illnessField, 0, 0);
        illnessSearch.add(searchIllnessBtn, 1, 0);
        wardIdField.setPromptText("Enter Ward ID");

        GridPane wardSearch = new GridPane();
        wardSearch.setHgap(15);

        wardSearch.add(wardIdField, 0, 0);
        wardSearch.add(countPatientsBtn, 1, 0);
        setupResultTable();

        Label resultHeading = new Label("Search Results");
        root.getChildren().addAll(
                heading,
                new Label("Search Patient by ID"),
                patientSearch,
                new Label("Search Patients by Illness"),
                illnessSearch,
                emergencyBtn,
                new Label("Count Patients in Ward"),
                wardSearch,
                resultHeading,
                resultTable);
        root.setPadding(new Insets(25));
        resultTable.setPrefHeight(300);
        searchPatientBtn.setOnAction(e -> searchPatientById());
        searchIllnessBtn.setOnAction(e -> searchPatientsByIllness());
        emergencyBtn.setOnAction(e -> showEmergencyPatients());
        countPatientsBtn.setOnAction(e -> countPatientsInWard());
    }

    private void setupResultTable() {
        TableColumn<String, String> resultColumn = new TableColumn<>("Result");
        resultColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue()));
        resultTable.getColumns().add(resultColumn);
        resultTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        resultTable.setPlaceholder(new Label("No results to display."));
    }

    private void searchPatientById() {
        String patientId = patientIdField.getText().trim();
        if (patientId.isEmpty()) {
            showWarning("Please enter a Patient ID.");
            return;
        }
        resultTable.getItems().clear();
        Patient patient = hospital.findPatient(patientId);
        if (patient == null) {
            showError("No patient found with ID: " + patientId);
            return;
        }
        String patientType;
        if (patient instanceof EmergencyPatient) {
            patientType = "Emergency Patient";
        } else {
            patientType = "Regular Patient";
        }
        resultTable.getItems().add("Patient ID: " + patient.getPatientId());
        resultTable.getItems().add("Name: " + patient.getName());
        resultTable.getItems().add("Age: " + patient.getAge());
        resultTable.getItems().add("Gender: " + patient.getGender());
        resultTable.getItems().add("Phone: " + patient.getPhoneNumber());
        resultTable.getItems().add("Category: " + patientType);
        if (patient instanceof RegularPatient) {
            RegularPatient regular = (RegularPatient) patient;
            resultTable.getItems().add("Illness: " + regular.getIllness());
        } else if (patient instanceof EmergencyPatient) {
            EmergencyPatient emergency = (EmergencyPatient) patient;
            resultTable.getItems().add("Condition: " + emergency.getCondition());
            resultTable.getItems().add("Emergency Level: " + emergency.getEmergencyLevel());
        }
    }

    private void searchPatientsByIllness() {
        String illness = illnessField.getText().trim();
        if (illness.isEmpty()) {
            showWarning("Please enter an illness or condition.");
            return;
        }
        resultTable.getItems().clear();
        int count = 0;
        for (Patient patient : hospital.getPatients()) {
            String patientCondition = "";
            if (patient instanceof RegularPatient) {
                RegularPatient regular = (RegularPatient) patient;
                patientCondition = regular.getIllness();
            } else if (patient instanceof EmergencyPatient) {
                EmergencyPatient emergency = (EmergencyPatient) patient;
                patientCondition = emergency.getCondition();
            }
            if (patientCondition != null && patientCondition.toLowerCase().contains(illness.toLowerCase())) {
                resultTable.getItems().add("Patient ID: " + patient.getPatientId() + " | Name: " + patient.getName() + " | Condition: " + patientCondition);
                count++;
            }
        }
        if (count == 0) {
            showInfo("No patients found with illness/condition: "+ illness);
        } else {
            resultTable.getItems().add(0,"Total matching patients: " + count);
        }
    }

    private void showEmergencyPatients() {
        resultTable.getItems().clear();
        int count = 0;
        for (Patient patient : hospital.getPatients()) {
            if (patient instanceof EmergencyPatient) {
                EmergencyPatient emergency = (EmergencyPatient) patient;
                resultTable.getItems().add("Patient ID: " + emergency.getPatientId() + " | Name: " + emergency.getName() + " | Condition: " + emergency.getCondition() + " | Emergency Level: " + emergency.getEmergencyLevel());
                count++;
            }
        }
        if (count == 0) {
            showInfo("No emergency patients registered.");
        } else {
            resultTable.getItems().add(0, "Total Emergency Patients: " + count);
        }
    }

    private void countPatientsInWard() {
        String wardId = wardIdField.getText().trim();
        if (wardId.isEmpty()) {
            showWarning("Please enter a Ward ID.");
            return;
        }
        resultTable.getItems().clear();
        Ward ward = hospital.findWard(wardId);
        if (ward == null) {
            showError("Ward not found with ID: " + wardId);
            return;
        }
        int count = ward.getPatientCount();
        resultTable.getItems().add("Ward ID: " + ward.getWardId());
        resultTable.getItems().add("Ward Name: " + ward.getWardName());
        resultTable.getItems().add("Admitted Patients: " + count + "/10");
        resultTable.getItems().add("Available Beds: " + (10 - count));
    }

    private void showWarning(String message) {
        new Alert(Alert.AlertType.WARNING, message).showAndWait();
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }

    private void showInfo(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }

    public VBox getRoot() {
        return root;
    }
}
