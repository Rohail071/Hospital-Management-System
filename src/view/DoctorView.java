package hospital.view;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class DoctorView {
    VBox root = new VBox(20);
    Label heading = new Label("Doctor Management");
    TextField idField = new TextField();
    TextField nameField = new TextField();
    TextField specialField = new TextField();

    Button registerBtn = new Button("Register Doctor");
    TextField searchDoctor = new TextField();
    TableView<String> doctorTable = new TableView<>();// TableView<Doctor> when backend ready, and so with other tables.

    public DoctorView() {
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        idField.setPromptText("Doctor ID");
        nameField.setPromptText("Doctor Name");
        specialField.setPromptText("Specialisation");
        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(15);
        form.add(idField, 0, 0);
        form.add(nameField, 1, 0);
        form.add(specialField, 0, 1);
        Label tableHeading = new Label("Registered Doctors");

        root.getChildren().addAll(
                heading,
                form,
                registerBtn,
                tableHeading,
                doctorTable);
        root.setPadding(new Insets(25));
        doctorTable.setPrefHeight(350);
    }

    public VBox getRoot() {
        return root;
    }
}