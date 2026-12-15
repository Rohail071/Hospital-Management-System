package hospital.view;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class WardView {
    VBox root = new VBox(20);
    Label heading = new Label("Ward Management");
    TextField wardIdField = new TextField();
    Button createWardBtn = new Button("Create Ward");

    ComboBox<String> wardSelect = new ComboBox<>();
    ComboBox<String> doctorSelect = new ComboBox<>();
    Button assignDoctorBtn = new Button("Assign Doctor");

    TextField patientIdField = new TextField();
    ComboBox<String> admissionWardSelect = new ComboBox<>();
    Button admitBtn = new Button("Admit Patient");
    Button dischargeBtn = new Button("Discharge Patient");

    TableView<String> wardTable = new TableView<>();

    public WardView() {
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        wardIdField.setPromptText("Ward Number");

        GridPane wardForm = new GridPane();
        wardForm.setHgap(15);
        wardForm.setVgap(15);
        wardForm.add(wardIdField, 0, 0);
        wardForm.add(createWardBtn, 1, 0);
        wardSelect.setPromptText("Select Ward");
        doctorSelect.setPromptText("Select Doctor");

        GridPane doctorForm = new GridPane();
        doctorForm.setHgap(15);
        doctorForm.setVgap(15);
        doctorForm.add(wardSelect, 0, 0);
        doctorForm.add(doctorSelect, 1, 0);
        doctorForm.add(assignDoctorBtn, 2, 0);

        patientIdField.setPromptText("Patient ID");
        admissionWardSelect.setPromptText("Select Ward");

        GridPane patientForm = new GridPane();
        patientForm.setHgap(15);
        patientForm.setVgap(15);
        patientForm.add(patientIdField, 0, 0);
        patientForm.add(admissionWardSelect, 1, 0);
        patientForm.add(admitBtn, 2, 0);
        patientForm.add(dischargeBtn, 3, 0);

        Label wardTableHeading = new Label("Registered Wards");

        root.getChildren().addAll(
                heading,
                new Label("Create Ward"),
                wardForm,
                new Label("Assign Supervising Doctor"),
                doctorForm,
                new Label("Patient Admission / Discharge"),
                patientForm,
                wardTableHeading,
                wardTable);
        root.setPadding(new Insets(25));
        wardTable.setPrefHeight(250);
    }

    public VBox getRoot() {
        return root;
    }
}