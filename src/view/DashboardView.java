package view;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Priority;

import javafx.scene.control.Button;
import javafx.scene.control.Label;

import javafx.geometry.Insets;
import javafx.geometry.Pos;

import model.Hospital;
import model.Patient;
import model.EmergencyPatient;

public class DashboardView {

        private Hospital hospital;

        private BorderPane root = new BorderPane();
        private VBox sidebar = new VBox();
        private HBox header = new HBox();
        private StackPane contentArea = new StackPane();

        private Button dashBtn = new Button("Dashboard");
        private Button patientBtn = new Button("Patients");
        private Button docBtn = new Button("Doctors");
        private Button wardBtn = new Button("Wards");
        private Button searchBtn = new Button("Search & Reports");

        private Label title = new Label("Hospital Management System");
        private Label subtitle = new Label("Admin Dashboard");

        private Label patientCountLabel = new Label("0");
        private Label doctorCountLabel = new Label("0");
        private Label wardCountLabel = new Label("0");
        private Label emergencyCountLabel = new Label("0");

        public DashboardView(Hospital hospital) {

                this.hospital = hospital;

                root.setLeft(sidebar);
                root.setTop(header);
                root.setCenter(contentArea);

                String css = getClass().getResource("/resources/DashboardView.css").toExternalForm();

                root.getStylesheets().add(css);

                sidebar.getStyleClass().add("sidebar");
                header.getStyleClass().add("header");
                contentArea.getStyleClass().add("contentArea");

                title.getStyleClass().add("appTitle");
                subtitle.getStyleClass().add("appSubtitle");

                sidebar.getChildren().addAll(
                                dashBtn, patientBtn, docBtn, wardBtn, searchBtn);

                dashBtn.getStyleClass().add("navBtn");
                patientBtn.getStyleClass().add("navBtn");
                docBtn.getStyleClass().add("navBtn");
                wardBtn.getStyleClass().add("navBtn");
                searchBtn.getStyleClass().add("navBtn");

                header.getChildren().addAll(title, subtitle);

                sidebar.setSpacing(10);
                sidebar.setPadding(new Insets(20));

                header.setSpacing(15);
                header.setPadding(new Insets(20));

                VBox dashboardContent = new VBox(25);
                dashboardContent.setPadding(new Insets(30));
                dashboardContent.setAlignment(Pos.TOP_LEFT);

                Label welcome = new Label("Welcome to Hospital Management System");

                welcome.setStyle(
                                "-fx-font-size: 26px;" +
                                                "-fx-font-weight: bold;" +
                                                "-fx-text-fill: #172554;");

                Label overview = new Label("Hospital Overview");

                overview.setStyle(
                                "-fx-font-size: 22px;" +
                                                "-fx-font-weight: bold;" +
                                                "-fx-text-fill: #334155;");

                VBox stats = new VBox(20);
                stats.setMaxWidth(Double.MAX_VALUE);

                HBox firstRow = new HBox(20);
                HBox secondRow = new HBox(20);

                firstRow.setAlignment(Pos.CENTER_LEFT);
                secondRow.setAlignment(Pos.CENTER_LEFT);

                firstRow.setMaxWidth(Double.MAX_VALUE);
                secondRow.setMaxWidth(Double.MAX_VALUE);

                VBox patientCard = createCard("Total Patients", patientCountLabel,
                                "#1E40AF", "#1D4ED8");
                VBox doctorCard = createCard("Total Doctors", doctorCountLabel,
                                "#1E40AF", "#1E40AF");
                VBox wardCard = createCard("Total Wards", wardCountLabel,
                                "#1E40AF", "#1E40AF");

                VBox emergencyCard = createCard("Emergency Patients",
                                emergencyCountLabel, "#991B1B", "#DC2626");

                HBox.setHgrow(patientCard, Priority.ALWAYS);
                HBox.setHgrow(doctorCard, Priority.ALWAYS);
                HBox.setHgrow(wardCard, Priority.ALWAYS);
                HBox.setHgrow(emergencyCard, Priority.ALWAYS);

                firstRow.getChildren().addAll(patientCard, doctorCard);
                secondRow.getChildren().addAll(wardCard, emergencyCard);

                stats.getChildren().addAll(firstRow, secondRow);
                Label quickHeading = new Label("Quick Actions");

                quickHeading.setStyle(
                                "-fx-font-size: 24px;" +
                                                "-fx-font-weight: bold;" +
                                                "-fx-text-fill: #334155;");
                HBox quickActions = new HBox(15);
                quickActions.setAlignment(Pos.CENTER_LEFT);

                Button addPatient = new Button("Register Patient");
                Button addDoctor = new Button("Register Doctor");

                addPatient.setOnAction(e -> patientBtn.fire());
                addDoctor.setOnAction(e -> docBtn.fire());

                quickActions.getChildren().addAll(addPatient, addDoctor);

                dashboardContent.getChildren().addAll(
                                welcome,
                                overview,
                                stats,
                                quickHeading,
                                quickActions);

                updateDashboardStats();
                showContent(dashboardContent);
                patientBtn.setOnAction(e -> {
                        PatientView patientView = new PatientView(hospital);
                        showContent(patientView.getRoot());
                });

                docBtn.setOnAction(e -> {
                        DoctorView doctorView = new DoctorView(hospital);
                        showContent(doctorView.getRoot());
                });

                wardBtn.setOnAction(e -> {
                        WardView wardView = new WardView(hospital);
                        showContent(wardView.getRoot());
                });

                searchBtn.setOnAction(e -> {
                        SearchView searchView = new SearchView(hospital);
                        showContent(searchView.getRoot());
                });

                dashBtn.setOnAction(e -> {
                        updateDashboardStats();
                        showContent(dashboardContent);
                });
        }

        private VBox createCard(
                        String heading,
                        Label countLabel,
                        String headingColor,
                        String countColor) {

                VBox card = new VBox(15);

                card.setAlignment(Pos.CENTER_LEFT);
                card.setPadding(new Insets(30));
                card.setPrefHeight(190);
                card.setMinWidth(0);
                card.setMaxWidth(Double.MAX_VALUE);

                card.setStyle(
                                "-fx-background-color: white;" +
                                                "-fx-background-radius: 12;" +
                                                "-fx-border-color: #E2E8F0;" +
                                                "-fx-border-radius: 12;" +
                                                "-fx-border-width: 1;");

                Label cardHeading = new Label(heading);

                cardHeading.setStyle(
                                "-fx-font-size: 23px;" +
                                                "-fx-font-weight: bold;" +
                                                "-fx-text-fill: " + headingColor + ";");
                countLabel.setStyle(
                                "-fx-font-size: 55px;" +
                                                "-fx-font-weight: bold;" +
                                                "-fx-text-fill: " + countColor + ";");
                card.getChildren().addAll(cardHeading, countLabel);
                return card;
        }

        private void updateDashboardStats() {
                patientCountLabel.setText(
                                String.valueOf(hospital.getPatients().size()));

                doctorCountLabel.setText(
                                String.valueOf(hospital.getDoctors().size()));

                wardCountLabel.setText(
                                String.valueOf(hospital.getWards().size()));

                int emergencyCount = 0;

                for (Patient patient : hospital.getPatients()) {
                        if (patient instanceof EmergencyPatient) {
                                emergencyCount++;
                        }
                }

                emergencyCountLabel.setText(
                                String.valueOf(emergencyCount));
        }

        private void showContent(VBox content) {
                contentArea.getChildren().setAll(content);
        }

        public BorderPane getRoot() {
                return root;
        }
}
