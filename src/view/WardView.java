package hospital.view;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.beans.property.SimpleStringProperty;
import model.Hospital;
import model.Ward;
import model.Doctor;
import model.Patient;
import persistence.HospitalPersistence;

public class WardView {
    private Hospital hospital;
    private VBox root = new VBox(20);
    private Label heading = new Label("Ward Management");
    private TextField wardIdField = new TextField();
    private TextField wardNameField = new TextField();
    private ComboBox<String> createDoctorSelect = new ComboBox<>();
    private Button createWardBtn = new Button("Create Ward");
    private ComboBox<String> wardSelect = new ComboBox<>();
    private ComboBox<String> doctorSelect = new ComboBox<>();
    private Button assignDoctorBtn = new Button("Assign Doctor");
    private ComboBox<String> admissionPatientSelect = new ComboBox<>();
    private ComboBox<String> admissionWardSelect = new ComboBox<>();
    private Button admitBtn = new Button("Admit Patient");
    private ComboBox<String> dischargePatientSelect = new ComboBox<>();
    private Button dischargeBtn = new Button("Discharge Patient");
    private TableView<Ward> wardTable = new TableView<>();
    private Button deleteWardBtn = new Button("Delete Selected Ward");
    private ComboBox<String> viewWardSelect = new ComboBox<>();
    private TableView<Patient> wardPatientTable = new TableView<>();
    private Label patientCountLabel = new Label("Select a ward to view its patients.");

    public WardView(Hospital hospital) {
        this.hospital = hospital;
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        wardIdField.setPromptText("Ward ID");
        wardNameField.setPromptText("Ward Name");
        createDoctorSelect.setPromptText("Select Supervising Doctor");
        GridPane wardForm = new GridPane();
        wardForm.setHgap(15);
        wardForm.setVgap(15);
        wardForm.add(wardIdField, 0, 0);
        wardForm.add(wardNameField, 1, 0);
        wardForm.add(createDoctorSelect, 2, 0);
        wardForm.add(createWardBtn, 3, 0);
        wardSelect.setPromptText("Select Ward");
        doctorSelect.setPromptText("Select Doctor");
        GridPane doctorForm = new GridPane();
        doctorForm.setHgap(15);
        doctorForm.setVgap(15);
        doctorForm.add(wardSelect, 0, 0);
        doctorForm.add(doctorSelect, 1, 0);
        doctorForm.add(assignDoctorBtn, 2, 0);
        admissionPatientSelect.setPromptText("Select Patient");
        admissionWardSelect.setPromptText("Select Ward");
        GridPane admissionForm = new GridPane();
        admissionForm.setHgap(15);
        admissionForm.setVgap(15);
        admissionForm.add(admissionPatientSelect, 0, 0);
        admissionForm.add(admissionWardSelect, 1, 0);
        admissionForm.add(admitBtn, 2, 0);
        dischargePatientSelect.setPromptText("Select Admitted Patient");
        GridPane dischargeForm = new GridPane();
        dischargeForm.setHgap(15);
        dischargeForm.setVgap(15);
        dischargeForm.add(dischargePatientSelect, 0, 0);
        dischargeForm.add(dischargeBtn, 1, 0);
        Label wardTableHeading = new Label("Registered Wards");
        VBox wardTableSection = new VBox(10, wardTableHeading, wardTable, deleteWardBtn);
        Label patientTableHeading = new Label("Patients in Selected Ward");
        viewWardSelect.setPromptText("Select Ward");
        HBox patientInfo = new HBox(10, viewWardSelect, patientCountLabel);
        patientInfo.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        VBox patientTableSection = new VBox(10, patientTableHeading, patientInfo, wardPatientTable);
        HBox tablesContainer = new HBox(20, wardTableSection, patientTableSection);
        HBox.setHgrow(wardTableSection, Priority.ALWAYS);
        HBox.setHgrow(patientTableSection, Priority.ALWAYS);
        wardTableSection.setPrefWidth(500);
        patientTableSection.setPrefWidth(500);
        wardTableSection.setMinWidth(0);
        patientTableSection.setMinWidth(0);
        wardTable.setPrefHeight(250);
        wardPatientTable.setPrefHeight(250);
        wardTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        wardPatientTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        root.getChildren().addAll(
                heading,
                new Label("Create Ward"),
                wardForm,
                new Label("Assign Supervising Doctor"),
                doctorForm,
                new Label("Patient Admission"),
                admissionForm,
                new Label("Patient Discharge"),
                dischargeForm,
                tablesContainer);
        root.setPadding(new Insets(25));
        refreshDoctorDropdowns();
        setupWardTable();
        setupWardPatientTable();
        refreshWardDropdowns();
        refreshPatientDropdowns();
        refreshWardTable();
        createWardBtn.setOnAction(e -> createWard());
        deleteWardBtn.setOnAction(e -> deleteSelectedWard());
        assignDoctorBtn.setOnAction(e -> assignDoctor());
        admitBtn.setOnAction(e -> admitPatient());
        dischargeBtn.setOnAction(e -> dischargePatient());
        viewWardSelect.setOnAction(e -> refreshWardPatientTable());
    }

    private void refreshDoctorDropdowns() {
        createDoctorSelect.getItems().clear();
        doctorSelect.getItems().clear();
        for (Doctor doctor : hospital.getDoctors()) {
            String doctorInfo = doctor.getDoctorId() + " - " + doctor.getName();
            createDoctorSelect.getItems().add(doctorInfo);
            doctorSelect.getItems().add(doctorInfo);
        }
    }

    private void createWard() {
        String wardId = wardIdField.getText().trim();
        String wardName = wardNameField.getText().trim();
        String selectedDoctor = createDoctorSelect.getValue();
        if (wardId.isEmpty() || wardName.isEmpty() || selectedDoctor == null) {
            showWarning("Please enter Ward ID, Ward Name, and select a doctor.");
            return;
        }
        String doctorId = selectedDoctor.split(" - ", 2)[0];
        Doctor doctor = hospital.findDoctor(doctorId);
        if (doctor == null) {
            showError("Selected doctor not found.");
            return;
        }
        Ward ward = new Ward(wardId, wardName, doctor);
        if (hospital.addWard(ward)) {
            showSuccess("Ward created successfully!");
            wardIdField.clear();
            wardNameField.clear();
            createDoctorSelect.getSelectionModel().clearSelection();
            refreshWardDropdowns();
            refreshWardTable();
        } else {
            showError("Ward ID already exists or supervising doctor is not registered.");
        }
    }

    private void deleteSelectedWard() {
        Ward selectedWard = wardTable.getSelectionModel().getSelectedItem();

        if (selectedWard == null) {
            showWarning("Please select a ward from the Registered Wards table.");
            return;
        }

        // Prevent orphaning admitted patients when a ward is removed.
        if (selectedWard.getPatientCount() > 0) {
            showWarning("This ward still has admitted patients. Discharge all patients before deleting it.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirm Ward Deletion");
        confirmation.setHeaderText("Delete " + selectedWard.getWardName() + "?");
        confirmation.setContentText("This action cannot be undone.");

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            return;
        }

        if (hospital.removeWard(selectedWard.getWardId())) {
            refreshWardTable();
            refreshWardDropdowns();
            refreshWardPatientTable();

            if (new HospitalPersistence().saveHospital(hospital)) {
                showSuccess("Ward deleted and changes saved successfully.");
            } else {
                showError("Ward was deleted, but saving the change failed.");
            }
        } else {
            showError("Ward could not be deleted.");
        }
    }

    private void assignDoctor() {
        String selectedWard = wardSelect.getValue();
        String selectedDoctor = doctorSelect.getValue();
        if (selectedWard == null || selectedDoctor == null) {
            showWarning("Please select both a ward and a doctor.");
            return;
        }
        String wardId = selectedWard.split(" - ", 2)[0];
        String doctorId = selectedDoctor.split(" - ", 2)[0];
        if (hospital.assignDoctorToWard(wardId, doctorId)) {
            showSuccess("Supervising doctor assigned successfully!");
            refreshWardTable();
            wardSelect.getSelectionModel().clearSelection();
            doctorSelect.getSelectionModel().clearSelection();
        } else {
            showError("Ward or doctor not found.");
        }
    }

    private void admitPatient() {
        String selectedPatient = admissionPatientSelect.getValue();
        String selectedWard = admissionWardSelect.getValue();
        if (selectedPatient == null || selectedWard == null) {
            showWarning("Please select a patient and a ward.");
            return;
        }
        String patientId = selectedPatient.split(" - ", 2)[0];
        String wardId = selectedWard.split(" - ", 2)[0];
        Patient patient = hospital.findPatient(patientId);
        Ward ward = hospital.findWard(wardId);
        if (patient == null) {
            showError("Patient not found.");
            return;
        }
        if (ward == null) {
            showError("Ward not found.");
            return;
        }
        if (ward.getPatientCount() >= 10) {
            showError("Ward is full! Maximum capacity is 10 patients.");
            return;
        }
        if (hospital.admitPatient(patientId, wardId)) {
            showSuccess("Patient admitted successfully to " + ward.getWardName());
            admissionPatientSelect.getSelectionModel().clearSelection();
            admissionWardSelect.getSelectionModel().clearSelection();
            refreshPatientDropdowns();
            refreshWardTable();
            refreshWardPatientTable();
        } else {
            showError("Patient is already admitted or admission failed.");
        }
    }

    private void dischargePatient() {
        String selectedPatient = dischargePatientSelect.getValue();
        if (selectedPatient == null) {
            showWarning("Please select an admitted patient.");
            return;
        }
        String patientId = selectedPatient.split(" - ", 2)[0];
        if (hospital.dischargePatient(patientId)) {
            showSuccess("Patient discharged successfully!");
            dischargePatientSelect.getSelectionModel().clearSelection();
            refreshPatientDropdowns();
            refreshWardTable();
            refreshWardPatientTable();
        } else {
            showError("Patient discharge failed.");
        }
    }

    private void refreshWardDropdowns() {
        String previousViewSelection = viewWardSelect.getValue();
        wardSelect.getItems().clear();
        admissionWardSelect.getItems().clear();
        viewWardSelect.getItems().clear();
        for (Ward ward : hospital.getWards()) {
            String wardInfo = ward.getWardId() + " - " + ward.getWardName();
            wardSelect.getItems().add(wardInfo);
            admissionWardSelect.getItems().add(wardInfo);
            viewWardSelect.getItems().add(wardInfo);
        }
        if (previousViewSelection != null && viewWardSelect.getItems().contains(previousViewSelection)) {
            viewWardSelect.setValue(previousViewSelection);
        } else {
            wardPatientTable.getItems().clear();
            patientCountLabel.setText("Select a ward to view its patients.");
        }
    }

    private void refreshPatientDropdowns() {
        admissionPatientSelect.getItems().clear();
        dischargePatientSelect.getItems().clear();
        for (Patient patient : hospital.getPatients()) {
            String patientInfo = patient.getPatientId() + " - " + patient.getName();
            admissionPatientSelect.getItems().add(patientInfo);
        }
        for (Ward ward : hospital.getWards()) {
            for (Patient patient : ward.getPatients()) {
                String patientInfo = patient.getPatientId() + " - " + patient.getName();
                dischargePatientSelect.getItems().add(patientInfo);
            }
        }
    }

    private void setupWardTable() {
        TableColumn<Ward, String> idColumn = new TableColumn<>("Ward ID");
        idColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getWardId()));
        TableColumn<Ward, String> nameColumn = new TableColumn<>("Ward Name");
        nameColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getWardName()));
        TableColumn<Ward, String> doctorColumn = new TableColumn<>("Supervising Doctor");
        doctorColumn.setCellValueFactory(
                data -> new SimpleStringProperty(data.getValue().getSupervisingDoctor().getName()));
        TableColumn<Ward, String> occupancyColumn = new TableColumn<>("Occupancy");
        occupancyColumn
                .setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPatientCount() + "/10"));
        wardTable.getColumns().setAll(idColumn, nameColumn, doctorColumn, occupancyColumn);
    }

    private void refreshWardTable() {
        wardTable.getItems().setAll(hospital.getWards());
    }

    private void setupWardPatientTable() {
        TableColumn<Patient, String> idColumn = new TableColumn<>("Patient ID");
        idColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPatientId()));
        TableColumn<Patient, String> nameColumn = new TableColumn<>("Patient Name");
        nameColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        TableColumn<Patient, String> ageColumn = new TableColumn<>("Age");
        ageColumn.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getAge())));
        TableColumn<Patient, String> genderColumn = new TableColumn<>("Gender");
        genderColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getGender()));
        TableColumn<Patient, String> phoneColumn = new TableColumn<>("Phone Number");
        phoneColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPhoneNumber()));
        wardPatientTable.getColumns().setAll(idColumn, nameColumn, ageColumn, genderColumn, phoneColumn);
    }

    private void refreshWardPatientTable() {
        String selectedWard = viewWardSelect.getValue();
        if (selectedWard == null) {
            wardPatientTable.getItems().clear();
            patientCountLabel.setText("Select a ward to view its patients.");
            return;
        }
        String wardId = selectedWard.split(" - ", 2)[0];
        Ward ward = hospital.findWard(wardId);
        if (ward == null) {
            wardPatientTable.getItems().clear();
            patientCountLabel.setText("Ward not found.");
            return;
        }
        wardPatientTable.getItems().setAll(ward.getPatients());
        int count = ward.getPatientCount();
        patientCountLabel.setText("Patients: " + count + "/10");
        if (count == 0) {
            patientCountLabel.setText("No patients currently admitted (0/10).");
        }
    }

    private void showSuccess(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).showAndWait();
    }

    private void showWarning(String message) {
        new Alert(Alert.AlertType.WARNING, message).showAndWait();
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }

    public VBox getRoot() {
        return root;
    }
}