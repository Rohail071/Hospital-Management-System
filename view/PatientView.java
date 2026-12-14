package hospital.view;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class PatientView {
    VBox root = new VBox(20);
    Label heading = new Label("Patient Management");
    

    TextField idField = new TextField();
    TextField nameField = new TextField();
    TextField ageField = new TextField();
    TextField illnessField = new TextField();

    ComboBox<String> patientType = new ComboBox<>();
    TextField emergencyLevelField = new TextField();
    Button registerBtn = new Button("Register Patient");
    TableView<String> patientTable = new TableView<>();

    public PatientView() {
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        idField.setPromptText("Patient ID");
        nameField.setPromptText("Patient Name");
        ageField.setPromptText("Age");
        illnessField.setPromptText("Illness");

        patientType.getItems().addAll("Regular", "Emergency");
        patientType.setPromptText("Select Patient Type");

        emergencyLevelField.setPromptText("Emergency Level (1-5)");
        emergencyLevelField.setDisable(true);

        patientType.setOnAction(e -> {
            emergencyLevelField.setDisable(!patientType.getValue().equals("Emergency"));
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

        Label tableHeading = new Label("Registered Patients");

        root.getChildren().addAll(
                heading,
                form,
                registerBtn,
                tableHeading,
                patientTable);

        root.setPadding(new Insets(25));
        patientTable.setPrefHeight(350);
    }

    public VBox getRoot() {
        return root;
    }

}