package hospital.view;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class SearchView {
    VBox root = new VBox(20);
    Label heading = new Label("Search & Reports");
    TextField patientIdField = new TextField();
    Button searchPatientBtn = new Button("Search Patient");
    TextField illnessField = new TextField();
    Button searchIllnessBtn = new Button("Search Illness");
    Button emergencyBtn = new Button("Show Emergency Patients");
    TextField wardIdField = new TextField();
    Button countPatientsBtn = new Button("Count Patients");

    TableView<String> resultTable = new TableView<>();

    public SearchView() {
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        patientIdField.setPromptText("Enter Patient ID");
        illnessField.setPromptText("Enter Illness");
        wardIdField.setPromptText("Enter Ward Number");

        GridPane patientSearch = new GridPane();
        patientSearch.setHgap(15);
        patientSearch.add(patientIdField, 0, 0);
        patientSearch.add(searchPatientBtn, 1, 0);

        GridPane illnessSearch = new GridPane();
        illnessSearch.setHgap(15);
        illnessSearch.add(illnessField, 0, 0);
        illnessSearch.add(searchIllnessBtn, 1, 0);

        GridPane wardSearch = new GridPane();
        wardSearch.setHgap(15);
        wardSearch.add(wardIdField, 0, 0);
        wardSearch.add(countPatientsBtn, 1, 0);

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
                resultTable
        );

        root.setPadding(new Insets(25));
        resultTable.setPrefHeight(300);
    }

    public VBox getRoot() {
        return root;
    }
}